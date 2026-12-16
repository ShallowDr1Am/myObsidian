// 参考骨架·对照 dgw 缺陷 D8（回调无鉴权）、D9（switch 缺 break 穿透）、D7（日志丢栈）。
package com.learn.workorder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.Map;
import java.util.function.Consumer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 倚天回调岗（D1 拆分后的收回调岗）：只负责「验明正身，按类型分发给对应处理器」。
 * D8：✅ 内网也应鉴权。dgw 认为内网来的回调都可信，等于住在同一个小区就不锁卧室门；
 * 内网里任何一台被攻陷的机器都能伪造回调改审批结果，所以先验签名再干活。
 * D9：dgw 的 switch 里 TASK_AGREE 缺 break，一路穿透掉进 default，像多米诺骨牌推倒一张全倒；
 * 这里改成「类型到处理器」的 Map 分发，像快递柜一格一钥匙，一个包裹只进一个格子，物理上杜绝穿透。
 */
@RestController
@RequestMapping("/yt/callback")
public class YtCallbackController {

    private static final Logger log = LoggerFactory.getLogger(YtCallbackController.class);

    private final String secret;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, Consumer<JsonNode>> handlers;

    public YtCallbackController(@Value("${yt.callback.secret}") String secret) {
        this.secret = secret; // 与倚天侧约定的共享密钥，从配置读，不写死在代码里。
        this.handlers = Map.of(
                "TASK_AGREE", this::handleAgree,
                "TASK_REJECT", this::handleReject,
                "TASK_CANCEL", this::handleCancel);
    }

    /** 倚天审批结果回调入口。rawBody 收原始报文字符串，验签要对原文算指纹，不能先反序列化再拼回去。 */
    @PostMapping("/notify")
    public Map<String, Object> onCallback(@RequestBody String rawBody,
                                          @RequestHeader("X-Yt-Sign") String sign) {
        if (!verifySign(rawBody, sign)) {
            log.warn("倚天回调验签失败，拒绝处理");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "回调签名不合法");
        }
        try {
            JsonNode node = objectMapper.readTree(rawBody);
            String taskType = node.path("taskType").asText();
            Consumer<JsonNode> handler = handlers.get(taskType); // D9：查表分发，查不到就明确忽略。
            if (handler == null) {
                log.warn("未知回调类型 {}，忽略", taskType);
                return Collections.singletonMap("code", "IGNORED");
            }
            handler.accept(node);
            return Collections.singletonMap("code", "OK");
        } catch (Exception e) {
            // D7：log.error 带异常对象 e，留住栈（事故现场照片）。
            log.error("处理倚天回调失败，body {}", rawBody, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "回调处理失败", e);
        }
    }

    /** 验签：用共享密钥对报文算 HMAC-SHA256（带密钥的指纹算法，没密钥伪造不出指纹），与请求头指纹比对。 */
    private boolean verifySign(String rawBody, String sign) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            // 常数时间比对（对错都花同样时间），防止攻击者靠响应快慢逐位猜出指纹。
            return MessageDigest.isEqual(hex.toString().getBytes(StandardCharsets.UTF_8),
                    sign.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("验签计算异常", e); // D7：带 e。
            return false;
        }
    }

    // 三个处理器仅打印示意：真实项目这里调回调服务改工单状态，controller 不直接摸数据库（D1 单一职责）。
    private void handleAgree(JsonNode node) {
        log.info("审批通过，工单 {}", node.path("workorderId").asText());
    }

    private void handleReject(JsonNode node) {
        log.info("审批驳回，工单 {}", node.path("workorderId").asText());
    }

    private void handleCancel(JsonNode node) {
        log.info("审批撤销，工单 {}", node.path("workorderId").asText());
    }
}
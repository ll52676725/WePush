package com.fangxuele.tool.push.logic.msgsender;

/**
 * <pre>
 * 微信客服消息优先消息发送器
 * </pre>
 *
 * @author <a href="https://github.com/rememberber">RememBerBer</a>
 * @since 2019/6/15.
 */
public class WxKefuPriorMsgSender implements IMsgSender {

    private WxMpTemplateMsgSender wxMpTemplateMsgSender;
    private WxKefuMsgSender wxKefuMsgSender;

    public WxKefuPriorMsgSender() {
        wxMpTemplateMsgSender = new WxMpTemplateMsgSender();
        wxKefuMsgSender = new WxKefuMsgSender();
    }

    @Override
    public SendResult send(String[] msgData) {
        long startTime = System.currentTimeMillis();
        SendResult sendResult = new SendResult();

        SendResult kefuMsgSendResult = wxKefuMsgSender.send(msgData);
        if (!kefuMsgSendResult.isSuccess()) {
            SendResult mpMsgSendResult = wxMpTemplateMsgSender.send(msgData);
            if (!mpMsgSendResult.isSuccess()) {
                long endTime = System.currentTimeMillis();
                long latency = endTime - startTime;
                PushData.recordLatency(latency);
                return mpMsgSendResult;
            }
        }

        sendResult.setSuccess(true);
        long endTime = System.currentTimeMillis();
        long latency = endTime - startTime;
        PushData.recordLatency(latency);
        return sendResult;
    }

    @Override
    public SendResult asyncSend(String[] msgData) {
        return null;
    }
}

package cn.acheng1314.trans.ats.wangyou;

import lombok.Data;

/**
 * 观察者
 */
public interface Subscriber {

    void subscribe(MessageInfo messageInfo);

    @Data
    class MessageInfo {
        /**
         * 业务类型
         */
        private String type;

        /**
         * START DOING END
         */
        private String flag;

        /**
         * 是否成功
         */
        private boolean success;

        /**
         * 失败消息
         */
        private String msg;

        /**
         * 返回数据
         */
        private String data;

        /**
         * 是否是最终的结果
         */
        private int isLast;

        public MessageInfo() {

        }

        public static MessageInfo fail(String type, String flag, String msg) {
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.msg = msg;
            messageInfo.flag = flag;
            messageInfo.type = type;
            return messageInfo;
        }

        public static MessageInfo success(String type, String flag, String data, int isLast) {
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.flag = flag;
            messageInfo.type = type;
            messageInfo.data = data;
            messageInfo.isLast = isLast;
            messageInfo.success = true;
            return messageInfo;
        }

    }

}

package cn.acheng1314.rabbitmq.constants;

public interface QueueConstants {

    //异步推送队列
    String PUSH_QUEUE = "cloud_manager_push_queue";

    //支付交换机
    String PUSH_EXCHANGE = "cloud_manager_push_exchange";

    //支付路由
    String PUSH_ROUT_KEY = "cloud_manager_push_rout";

    //死信
    String PUSH_QUEUE_DLX = "dlx_cloud_manager_pay_success_queue";

    String PUSH_EXCHANGE_DLX = "dlx_cloud_manager_pay_success_exchange";

    String PUSH_ROUT_KEY_DLX = "dlx_cloud_manager_pay_success_rout";
}

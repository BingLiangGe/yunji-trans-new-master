package com.yunji.service;

public interface SmsService {

    boolean sendCodeMsg(String mobile, Integer smsType, String codeSign);

    boolean sendMsg(String mobileNumber, String msg);


}

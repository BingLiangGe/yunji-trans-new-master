package cn.acheng1314.trans.websoket.direct.component;

import cn.acheng1314.trans.enums.TranslatorNameEnum;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class DirectSeqComponent {

    private final ConcurrentHashMap<String, TranslatorNameEnum> seqMap = new ConcurrentHashMap<>();

    public void setTranslator(String seq, TranslatorNameEnum translator){
        seqMap.put(seq, translator);
    }

    public TranslatorNameEnum getTranslator(String seq){
        return seqMap.get(seq);
    }

    public void remove(String seq){
        seqMap.remove(seq);
    }
}

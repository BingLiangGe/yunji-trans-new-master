package cn.acheng1314.jacksonSerializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;

import java.io.IOException;

public class LongSerializer extends NumberSerializers.Base<Object> {
    public LongSerializer() {
        super(Long.class, JsonParser.NumberType.LONG, "number");
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (null == value) {
            gen.writeNumber(0L);
        } else {
            gen.writeNumber((Long) value);
        }
    }
}
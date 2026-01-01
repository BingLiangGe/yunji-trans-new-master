package cn.acheng1314.jacksonSerializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;

import java.io.IOException;

public class IntegerSerializer extends NumberSerializers.Base<Object> {
    public IntegerSerializer() {
        super(Integer.class, JsonParser.NumberType.INT, "number");
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (null == value) {
            gen.writeNumber(0);
        } else {
            gen.writeNumber((Integer) value);
        }
    }
}
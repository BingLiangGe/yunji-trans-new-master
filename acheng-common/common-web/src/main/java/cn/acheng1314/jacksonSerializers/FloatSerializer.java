package cn.acheng1314.jacksonSerializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;

import java.io.IOException;

public class FloatSerializer extends NumberSerializers.Base<Object> {

    public FloatSerializer() {
        super(Float.class, JsonParser.NumberType.FLOAT, "number");
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (null == value) {
            gen.writeNumber(0.00f);
        } else {
            gen.writeNumber((Float) value);
        }
    }
}
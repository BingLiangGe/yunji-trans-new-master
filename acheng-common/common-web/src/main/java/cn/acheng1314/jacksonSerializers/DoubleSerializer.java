package cn.acheng1314.jacksonSerializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;

import java.io.IOException;

public class DoubleSerializer extends NumberSerializers.Base<Object> {
    public DoubleSerializer() {
        super(Double.class, JsonParser.NumberType.DOUBLE, "number");
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (null == value) {
            gen.writeNumber(0.00d);
        } else {
            gen.writeNumber((Double) value);
        }
    }

    @Override
    public void serializeWithType(Object value, JsonGenerator g, SerializerProvider provider, TypeSerializer typeSer) throws IOException {
        Double d = (Double) value;
        if (notFinite(d)) {
            WritableTypeId typeIdDef = typeSer.writeTypePrefix(g, typeSer.typeId(value, JsonToken.VALUE_NUMBER_FLOAT));
            g.writeNumber(d);
            typeSer.writeTypeSuffix(g, typeIdDef);
        } else {
            g.writeNumber(d);
        }

    }

    public static boolean notFinite(double value) {
        return Double.isNaN(value) || Double.isInfinite(value);
    }
}
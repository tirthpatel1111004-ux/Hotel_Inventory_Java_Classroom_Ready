package hotel.util;
import java.util.*;
import hotel.data.Repository;
public class Json {
    public static String of(Object value) {
        if(value==null)return "null";
        if(value instanceof String s)return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r")+"\"";
        if(value instanceof Number||value instanceof Boolean)return value.toString();
        if(value instanceof Repository.Item i) return of(Map.of("id",i.id(),"name",i.name(),"categoryId",i.categoryId(),"category",i.category(),"quantity",i.quantity(),"minimumQty",i.minimumQty(),"low",i.quantity()<=i.minimumQty()));
        if(value instanceof Repository.Category c)return of(Map.of("id",c.id(),"name",c.name()));
        if(value instanceof Map<?,?> m) {
            List<String> parts=new ArrayList<>();
            for(var e:m.entrySet())parts.add(of(e.getKey().toString())+":"+of(e.getValue()));
            return "{"+String.join(",",parts)+"}";
        }
        if(value instanceof Iterable<?> list) {
            List<String> parts=new ArrayList<>();
            for(Object i:list)parts.add(of(i));
            return "["+String.join(",",parts)+"]";
        }
        throw new IllegalArgumentException("Unsupported json type");
    }
}

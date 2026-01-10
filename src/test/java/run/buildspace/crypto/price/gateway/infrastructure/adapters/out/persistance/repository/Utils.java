package run.buildspace.crypto.price.gateway.infrastructure.adapters.out.persistance.repository;

import lombok.experimental.UtilityClass;

import java.util.LinkedHashMap;

@UtilityClass
public class Utils {
    public static LinkedHashMap<String, Object> linkedMapOf(Object... args) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i += 2) {
            map.put(args[i].toString(), args[i + 1]);
        }
        return map;
    }
}

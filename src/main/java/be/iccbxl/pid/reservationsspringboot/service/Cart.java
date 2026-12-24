package be.iccbxl.pid.reservationsspringboot.service;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/** Le panier : un par session, donc un par visiteur connecté */
@Component
@SessionScope
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    // id de la représentation → nombre de places
    private final Map<Long, Integer> items = new LinkedHashMap<>();

    public Map<Long, Integer> getItems() {
        return items;
    }

    public int getPlaces(long representationId) {
        return items.getOrDefault(representationId, 0);
    }

    public void add(long representationId, int places) {
        items.merge(representationId, places, Integer::sum);
    }

    public void remove(long representationId) {
        items.remove(representationId);
    }

    public void clear() {
        items.clear();
    }
}
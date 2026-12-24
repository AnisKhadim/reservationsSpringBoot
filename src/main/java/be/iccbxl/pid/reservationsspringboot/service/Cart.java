package be.iccbxl.pid.reservationsspringboot.service;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/** Le panier : un par session, donc un par visiteur connecté */
@Component
@SessionScope
public class Cart implements Serializable {
    private static final long serialVersionUID = 2L;

    // id de la représentation → sièges choisis
    private final Map<Long, Set<String>> items = new LinkedHashMap<>();

    public Map<Long, Set<String>> getItems() {
        return items;
    }

    public Set<String> getSeats(long representationId) {
        return items.getOrDefault(representationId, Set.of());
    }

    public int getPlaces(long representationId) {
        return getSeats(representationId).size();
    }

    public void add(long representationId, Set<String> seats) {
        items.computeIfAbsent(representationId, id -> new LinkedHashSet<>()).addAll(seats);
    }

    /** Retire des sièges, et la représentation s'il n'en reste plus */
    public void removeSeats(long representationId, Set<String> seats) {
        items.computeIfPresent(representationId, (id, chosen) -> {
            chosen.removeAll(seats);
            return chosen.isEmpty() ? null : chosen;
        });
    }

    public void remove(long representationId) {
        items.remove(representationId);
    }

    public void clear() {
        items.clear();
    }
}
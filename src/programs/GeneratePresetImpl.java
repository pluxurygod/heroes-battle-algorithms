package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int DEPTH = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> candidates = new ArrayList<>();
        if (unitList != null) {
            for (Unit unit : unitList) {
                if (unit != null && unit.getCost() > 0) candidates.add(unit);
            }
        }
        // Точное сравнение дробей без округления и переполнения int.
        candidates.sort((a, b) -> {
            int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                    (long) a.getBaseAttack() * b.getCost());
            if (attack != 0) return attack;
            return Long.compare((long) b.getHealth() * a.getCost(),
                    (long) a.getHealth() * b.getCost());
        });

        List<Unit> units = new ArrayList<>();
        Map<String, Integer> counts = new HashMap<>();
        int remaining = Math.max(0, maxPoints);
        int spent = 0;
        for (Unit prototype : candidates) {
            String type = prototype.getUnitType();
            int already = counts.getOrDefault(type, 0);
            int count = Math.min(TYPE_LIMIT - already, remaining / prototype.getCost());
            count = Math.min(count, HEIGHT * DEPTH - units.size());
            for (int i = 0; i < count; i++) {
                int position = units.size();
                int x = position % DEPTH;
                int y = position / DEPTH;
                Unit unit = new Unit(prototype.getName() + "_" + (already + i + 1), type,
                        prototype.getHealth(), prototype.getBaseAttack(), prototype.getCost(),
                        prototype.getAttackType(), copy(prototype.getAttackBonuses()),
                        copy(prototype.getDefenceBonuses()), x, y);
                unit.setAlive(true);
                units.add(unit);
            }
            counts.put(type, already + count);
            int price = count * prototype.getCost();
            remaining -= price;
            spent += price;
            if (remaining == 0 || units.size() == HEIGHT * DEPTH) break;
        }
        Army army = new Army(units);
        army.setPoints(spent);
        return army;
    }

    private Map<String, Double> copy(Map<String, Double> source) {
        return source == null ? new HashMap<>() : new HashMap<>(source);
    }
}

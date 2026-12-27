import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.*;
import programs.*;
import java.util.*;
import java.lang.reflect.Field;

public class AlgorithmsTest {
    private static int passed;
    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }
    private static void pass(String name) { passed++; System.out.println("PASS: " + name); }
    private static Unit unit(String name, int health, int attack, int cost, int x, int y) {
        Unit u = new Unit(name, name, health, attack, cost, "Close combat",
                new HashMap<>(), new HashMap<>(), x, y);
        u.setAlive(true);
        return u;
    }
    private static Army army(Unit... units) { return new Army(new ArrayList<>(Arrays.asList(units))); }
    private static void preset() {
        var g = new GeneratePresetImpl();
        Unit a = unit("A", 30, 20, 10, 0, 0);
        Unit b = unit("B", 25, 16, 8, 0, 0); // равная атака/цена, больше здоровье/цена
        Unit c = unit("C", 100, 1, 1, 0, 0);
        Unit d = unit("D", 10, 1, 5, 0, 0);
        b.getAttackBonuses().put("A", 0.3);
        Army selected = g.generate(Arrays.asList(c, d, b, a), 103);
        check(selected.getPoints() == 103, "points");
        check(selected.getUnits().size() == 17, "count");
        check(selected.getUnits().get(0).getUnitType().equals("B"), "health tie-break");
        check(selected.getUnits().stream().filter(u -> u.getUnitType().equals("B")).count() == 11, "cap");
        check(selected.getUnits().stream().map(Unit::getName).distinct().count() == 17, "unique names");
        check(selected.getUnits().stream().map(u -> u.getxCoordinate()+":"+u.getyCoordinate()).distinct().count() == 17, "unique cells");
        selected.getUnits().get(0).setHealth(1);
        selected.getUnits().get(0).getAttackBonuses().clear();
        check(b.getHealth() == 25 && b.getAttackBonuses().size() == 1, "independent copies");
        pass("preset: priority, tie, budget, 11/type, unique positions, copy");
        check(g.generate(List.of(a), 9).getUnits().isEmpty(), "budget below price");
        check(g.generate(List.of(a), -1).getPoints() == 0, "negative budget");
        check(g.generate(List.of(a,b,c,d), 10000).getUnits().size() == 44, "all caps");
        pass("preset: small/negative/large budgets");
    }
    private static void targets() {
        Unit a = unit("a",10,1,1,0,4), b = unit("b",10,1,1,1,4), c = unit("c",10,1,1,2,4);
        Unit d = unit("d",10,1,1,0,6), e = unit("e",10,1,1,2,7);
        var finder = new SuitableForAttackUnitsFinderImpl();
        List<List<Unit>> grid = List.of(List.of(a,d), List.of(b), List.of(c,e));
        check(new HashSet<>(finder.getSuitableUnits(grid, true)).equals(Set.of(c,d,e)), "left");
        check(new HashSet<>(finder.getSuitableUnits(grid, false)).equals(Set.of(a,d,e)), "right");
        c.setAlive(false);
        check(new HashSet<>(finder.getSuitableUnits(grid,true)).equals(Set.of(b,d,e)), "dead doesn't block");
        check(finder.getSuitableUnits(List.of(), true).isEmpty(), "empty");
        pass("targets: both directions, gap, corpse, empty");
    }
    private static void paths() {
        var f = new UnitTargetPathFinderImpl();
        Unit a=unit("a",10,1,1,1,2), t=unit("t",10,1,1,0,0);
        var path = f.getTargetPath(a,t,List.of(a,t));
        check(path.size()==3 && path.get(0).getX()==1 && path.get(0).getY()==2
                && path.get(2).getX()==0 && path.get(2).getY()==0, "inclusive diagonal");
        a.setxCoordinate(0); a.setyCoordinate(0); t.setxCoordinate(2); t.setyCoordinate(2);
        Unit block = unit("block",10,1,1,1,1);
        path=f.getTargetPath(a,t,List.of(a,t,block));
        check(path.size()==4, "shortest detour");
        check(path.stream().noneMatch(p->p.getX()==1&&p.getY()==1), "avoid occupied");
        block.setAlive(false);
        check(f.getTargetPath(a,t,List.of(a,t,block)).size()==3, "pass corpse");
        Unit b=unit("b",10,1,1,0,1), c=unit("c",10,1,1,1,0); block.setAlive(true);
        check(f.getTargetPath(a,t,List.of(a,t,b,c,block)).isEmpty(), "surrounded");
        check(f.getTargetPath(a,a,List.of(a)).size()==1, "same cell");
        t.setxCoordinate(27);
        check(f.getTargetPath(a,t,List.of(a,t)).isEmpty(), "outside");
        pass("path: diagonals, endpoints, obstacle, dead, unreachable, same cell, bounds");
    }
    private static void battle() throws Exception {
        Unit p1=unit("P1",10,6,1,24,1), p2=unit("P2",10,8,1,24,2);
        Unit c1=unit("C1",3,7,1,0,1), c2=unit("C2",10,2,1,0,2);
        Army p=army(p1,p2), c=army(c2,c1);
        List<String> moves=new ArrayList<>(), logs=new ArrayList<>();
        p1.setProgram(new Program(p1,p,c,null) { public Unit attack() {
            moves.add("P1"); c2.setHealth(0); c2.setAlive(false); return c2; } });
        p2.setProgram(new Program(p2,p,c,null) { public Unit attack() {
            moves.add("P2"); c1.setHealth(0); c1.setAlive(false); return c1; } });
        c1.setProgram(new Program(c1,c,p,null) { public Unit attack() {
            throw new AssertionError("dead C1 acted"); } });
        c2.setProgram(new Program(c2,c,p,null) { public Unit attack() {
            moves.add("C2"); p1.setHealth(9); return p1; } });
        SimulateBattleImpl sim=new SimulateBattleImpl();
        Field field=SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(sim,(PrintBattleLog)(attacker,target)->logs.add(attacker.getName()));
        sim.simulate(p,c);
        check(moves.equals(List.of("P2","C2","P1")), "priority/alternation/dead/stop: "+moves);
        check(moves.equals(logs), "logs");
        pass("battle: order, alternation, remove killed, log, termination");
        Unit lone=unit("L",10,1,1,24,1), other=unit("R",10,1,1,0,1);
        Army la=army(lone), ra=army(other);
        lone.setProgram(new Program(lone,la,ra,null) { public Unit attack() { return null; } });
        other.setProgram(new Program(other,ra,la,null) { public Unit attack() { return null; } });
        sim.simulate(la,ra);
        sim.simulate(army(), ra);
        pass("battle: no action and empty army");
    }
    public static void main(String[] args) throws Exception {
        preset(); targets(); paths(); battle();
        System.out.println("ALL " + passed + " test groups passed.");
    }
}

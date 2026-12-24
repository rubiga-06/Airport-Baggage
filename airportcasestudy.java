import java.util.*;

enum Priority { PRIORITY, NORMAL }

class Bag {
    final String id, destination;
    final Priority priority;
    Bag(String id, String destination, Priority priority) {
        if (id == null || destination == null || priority == null) {
            throw new IllegalArgumentException("Invalid input");
        }
        this.id = id;
        this.destination = destination;
        this.priority = Objects.requireNonNull(priority);
    }
}

class BeltSegment {
    private boolean ready = true;
    boolean isReady() { return ready; }
    void setReady(boolean ready) { this.ready = ready; }
}

class DestinationLane {
    final String name;
    private final int capacity;
    private final Queue<Bag> bags = new ArrayDeque<>();
    DestinationLane(String name, int capacity) {
        if (name == null || capacity <= 0) {
            throw new IllegalArgumentException("Invalid input");
        }
        this.name = name;
        this.capacity = capacity;
    }
    boolean hasSpace() { return bags.size() < capacity; }
    boolean accept(Bag bag) {
        if (bag == null || !hasSpace()) {
            return false;
        }
        bags.offer(bag);
        System.out.println("Lane " + name + " accepted " + bag.id);
        return true;
    }
    Bag dispatch() {
        Bag bag = bags.poll();
        if (bag != null) {
            System.out.println("Lane " + name + " dispatched " + bag.id);
        }
        return bag;
    }
    int currentLoad() {
        return bags.size();
    }
}

class Diverter {
    void divert(Bag bag, DestinationLane lane) {
        if (!lane.accept(bag)) {
            throw new IllegalStateException("Lane is full");
        }
    }
}

class BaggageRouter {
    private final Map<String, DestinationLane> lanes = new HashMap<>();
    private final BeltSegment segment;
    private final Diverter diverter = new Diverter();
    private final PriorityQueue<Bag> buffer = new PriorityQueue<>(
        Comparator.comparing((Bag b) -> b.priority).thenComparing(b -> b.id)
    );
    private final Set<String> seen = new HashSet<>();
    private final int bufferCapacity;
    BaggageRouter(BeltSegment segment, int bufferCapacity) {
        if (segment == null || bufferCapacity <= 0) {
            throw new IllegalArgumentException("Invalid input");
        }
        this.segment = segment;
        this.bufferCapacity = bufferCapacity;
    }
    void addLane(DestinationLane lane) {
        if (lane != null) {
            lanes.put(lane.name, lane);
        }
    }

    void route(Bag bag) {
        if (bag == null) return;

        if (!seen.add(bag.id)) {
            System.out.println("Rejected " + bag.id + ": duplicate id");
            return;
        }
        DestinationLane lane = lanes.get(bag.destination);
        if (lane == null) {
            System.out.println("Rejected " + bag.id + ": unknown destination");
            return;
        }
        if (!segment.isReady()) {
            bufferOrReject(bag, "belt segment not ready");
            return;
        }
        if (lane.hasSpace()) {
            diverter.divert(bag, lane);
        } else {
            bufferOrReject(bag, "destination lane full");
        }
    }

    private void bufferOrReject(Bag bag, String reason) {
        if (buffer.size() < bufferCapacity) {
            buffer.offer(bag);
            System.out.println("Buffered " + bag.id + " (" + bag.priority + "): " + reason);
        } else {
            System.out.println("Rejected " + bag.id + ": " + reason + " & buffer full");
        }
    }

    void retryBuffered() {
        int n = buffer.size();
        List<Bag> unrouted = new ArrayList<>();
        while (n-- > 0 && !buffer.isEmpty()) {
            Bag bag = buffer.poll();
            DestinationLane lane = lanes.get(bag.destination);
            if (segment.isReady() && lane != null && lane.hasSpace()) {
                diverter.divert(bag, lane);
            } else {
                unrouted.add(bag);
            }
        }
        buffer.addAll(unrouted);
    }

    int bufferedCount() { return buffer.size(); }
}

class Sensor {
    private final BaggageRouter router;
    Sensor(BaggageRouter router) {
        if (router == null) {
            throw new IllegalArgumentException("Router cannot be null");
        }
        this.router = router;
    }
    void detect(Bag bag){
        if (bag == null) {
            System.out.println("Sensor rejected a null bag");
            return;
        }
        System.out.println("Sensor detected "+ bag.id);
        router.route(bag);
    }
}
public class airportcasestudy{
    public static void main(String[] args) {
        BeltSegment segment = new BeltSegment();
        BaggageRouter router = new BaggageRouter(segment, 10);
        DestinationLane laneA = new DestinationLane("A",1);
        DestinationLane laneB = new DestinationLane("B",2);
        router.addLane(laneA);
        router.addLane(laneB);
        Sensor sensor = new Sensor(router);
        sensor.detect(new Bag("B101", "A", Priority.NORMAL));
        segment.setReady(false);
        sensor.detect(new Bag("B102", "A", Priority.PRIORITY));
        sensor.detect(new Bag("B103", "B", Priority.NORMAL));
        sensor.detect(new Bag("B104", "A", Priority.NORMAL));
        segment.setReady(true);
        System.out.println("Buffered before retry: " + router.bufferedCount());
        laneA.dispatch();
        System.out.println("Lane A load after dispatch: " + laneA.currentLoad());
        router.retryBuffered();
        System.out.println("Buffered after retry: " + router.bufferedCount());
    }
}
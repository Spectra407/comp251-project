public class Flight {
    public final int id;
    public final String origin;
    public final String destination;
    public final int departure;
    public final int duration;
    public final int capacity;
    public final int profit;

    public Flight(int id, String origin, String destination,
                  int departure, int duration, int capacity, int profit) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.duration = duration;
        this.capacity = capacity;
        this.profit = profit;
    }

    public int arrival() {
        return departure + duration;
    }
}

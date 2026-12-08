import java.util.*;

/****************************
*
* COMP251 template file
*
* Final Project
*
*****************************/

public class Airline {
	private final List<Flight> flights;
	private final HashMap<String, String> airports;



	public Airline(List<Flight> flights, HashMap<String, String> airports) {
		this.flights = flights;
		this.airports = airports;
	}

	// Question 1
	public HashMap<String, List<Flight>> buildGraph() {
		HashMap<String, List<Flight>> graph = new HashMap<>();
		// TODO
		for (String i : this.airports.keySet()){
			graph.put(i, new ArrayList<Flight>());
		}

		for (Flight f : this.flights){
			graph.get(f.origin).add(f);
		}

		return graph;
	}
	// Time complexity of O(n+m)
	// Space complexity of O(n+m)
	// Make a graph of all the airports and the flights leaving from it
	// airline has n airports
	// m flights, each flight [start, end]
	// one way flights --> directional graph
	// current adjacency list uses an ArrayList for fast insertions since that's what we care about right now
	// later on we could change it to a balanced BST instead of ArrayList for faster lookups


	// Question 2
	public List<String> findRoundTrip() {
		return this.DFS(this.buildGraph());
	}
	// Time complexity of O(n+m) (build graph = O(n+m), DFS outer = O(n), DFSVisit = O(n+m)
	// Space complexity of O(n+m)
	// We can go with a greedy choice to just take the first airport and go from there attempting to find a round trip
	// If we can't find a round trip then we just move on to the next airport
	// A DFS would work
	// Return an empty list if no round trips exist


	private List<String> DFS(HashMap<String, List<Flight>> graph){
		// Init ArrayList of roundtrip
		List<String> trip = new ArrayList<>();

		// Init colorMap hashmap of airports
		HashMap<String, String> colorMap = new HashMap<>();
		for (String i : graph.keySet()){
			colorMap.put(i, "white");
		}
		for (String i : graph.keySet()){
			if (colorMap.get(i).equals("white")){
				List<String> memory = DFSVisit(i, graph, colorMap, trip);
				if (memory != null){
					return memory;
				}
			}
		}
		return trip;
	}
	// DFS outer loop time complexity of O(n)

	private List<String> DFSVisit(String airport, HashMap<String, List<Flight>> graph, HashMap<String, String> colorMap, List<String> trip){
		colorMap.put(airport, "grey");
		trip.add(airport);

		for (Flight flight : graph.get(airport)) {
			if (colorMap.get(flight.destination).equals("white")){
				List<String> memory = DFSVisit(flight.destination, graph, colorMap, trip);
				if (memory != null){
					return memory;
				}
			}
			else if (colorMap.get(flight.destination).equals("grey")){
				// Trim the beginning part that doesn't belong to the cycle
				trip.add(flight.destination);
				int firstIndex =0;
				for (int i=0; i<trip.size(); i++){
					if (trip.get(i).equals(flight.destination)){
						firstIndex = i;
						break;
					}
				}
				trip = new ArrayList<>(trip.subList(firstIndex, trip.size()));
				return trip;
			}
		}
		colorMap.put(airport, "black");
		trip.remove(trip.size()-1);
		return null;
	}
	// DFSVisit time complexity of O(n+m)

	// Question 3
	public List<List<String>> regions(int r) {
		List<List<String>> regions = new ArrayList<>();
		// TODO
		int numberOfSets = 0;
		DisjointSet<String> disjointAirports = new DisjointSet<>();
		for (String airportCode : this.airports.keySet()){
			disjointAirports.makeSet(airportCode);
			numberOfSets += 1;
		}

		List<Flight> ascendingFlights = new ArrayList<>(this.flights);
		ascendingFlights.sort(Comparator.comparingInt(flight -> flight.duration));

		for (Flight f : ascendingFlights) {
			if (numberOfSets == r){
				break;
			}
			if (disjointAirports.union(f.origin, f.destination)) {
				numberOfSets -= 1;
			}
		}
		if (numberOfSets != r){
			return -1;
		}
		// Go through the disjoint set and merge them into List<List<String>>
		HashMap<String, List<String>> groupings = new HashMap<>();
		for (String airportCode : this.airports.keySet()){
			String root = disjointAirports.find(airportCode);
			groupings.computeIfAbsent(root, k -> new ArrayList<>()).add(airportCode);
		}
		regions = new ArrayList<>(groupings.values());
		return regions;
	}
	// Use disjoint sets. Logic --> Start with n separate sets
	// Then union on the smallest edges until we have r sets

	// Question 4
	public List<String> largestGroup() {
		List<String> group = new ArrayList<>();
		// TODO
		return group;
	}

	// Question 5
	public int earliestArrival(String A, String B, int t0, int k) {
		// TODO
		return -1;
	}

	// Question 6
	public int maxStudents(String A, String B, int s) {
		// TODO
		return 0;
	}

	// Question 7
	public int bestCrewLoop(String home, int k) {
		// TODO
		return 0;
	}
}

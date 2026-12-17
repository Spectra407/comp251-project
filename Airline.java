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
	private int time;



	public Airline(List<Flight> flights, HashMap<String, String> airports) {
		this.flights = flights;
		this.airports = airports;
	}

	// Question 1
	public HashMap<String, List<Flight>> buildGraph() {
		HashMap<String, List<Flight>> graph = new HashMap<>();
		// DONE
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
		// DONE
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
		if (numberOfSets > r){
			String firstAirport = null;
			for (String airportCode : this.airports.keySet()){
				if (firstAirport == null){
					firstAirport = airportCode;
				}
				if (numberOfSets == r){
					break;
				}
				if (disjointAirports.union(firstAirport, airportCode)){
					numberOfSets -= 1;
				}
			}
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
		// First DFS
		HashMap<String, List<Flight>> graph = buildGraph();
		HashMap<String, Integer> finishingTimes = DFSFinishTime(graph);

		// Sort in descending finishing time order
		List<String> order = new ArrayList<>(this.airports.keySet());
		order.sort((a, b) -> Integer.compare(finishingTimes.get(b), finishingTimes.get(a)));

		// Second DFS on transpose graph
		HashMap<String, List<Flight>> transpose = buildGraphTranspose();
		Set<String> visited = new HashSet<>();
		List<String> largest = new ArrayList<>();

		for (String airport : order) {
			if (!visited.contains(airport)) {
				List<String> currentSCC = new ArrayList<>();
				collectSCC(airport, transpose, visited, currentSCC);
				if (currentSCC.size() > largest.size()) {
					largest = currentSCC;
				}
			}
		}

		return largest;
	}


	private HashMap<String, Integer> DFSFinishTime(HashMap<String, List<Flight>> graph){
		// Init colorMap hashmap of airports
		HashMap<String, String> colorMap = new HashMap<>();
		HashMap<String, Integer> finishingTime = new HashMap<>();
		HashMap<String, Integer> discoveryTime = new HashMap<>();

		this.time = 0;

		for (String i : graph.keySet()){
			colorMap.put(i, "white");
			finishingTime.put(i, null);
			discoveryTime.put(i, null);
		}
		for (String i : graph.keySet()){
			if (colorMap.get(i).equals("white")){
				DFSVisitFinishTime(i, graph, colorMap, finishingTime, discoveryTime);
			}
		}
		return finishingTime;
	}
	// DFSSCC outer loop time complexity of O(n)

	private void DFSVisitFinishTime(String airport, HashMap<String, List<Flight>> graph, HashMap<String, String> colorMap, HashMap<String, Integer> finishingTime, HashMap<String, Integer> discoveryTime){
		colorMap.put(airport, "grey");
		this.time += 1;
		discoveryTime.put(airport, this.time);

		for (Flight flight : graph.get(airport)) {
			if (colorMap.get(flight.destination).equals("white")){
				DFSVisitFinishTime(flight.destination, graph, colorMap, finishingTime, discoveryTime);
			}
		}
		colorMap.put(airport, "black");
		this.time +=1;
		finishingTime.put(airport, this.time);
	}
	// DFSVisitFinishTime time complexity of O(n+m)

	private HashMap<String, List<Flight>> buildGraphTranspose() {
		HashMap<String, List<Flight>> graph = new HashMap<>();

		for (String i : this.airports.keySet()){
			graph.put(i, new ArrayList<Flight>());
		}

		for (Flight f : this.flights){
			Flight reversedFlight = new Flight(f.id, f.destination, f.origin, f.departure, f.duration, f.capacity, f.profit);
			graph.get(f.destination).add(reversedFlight);
		}

		return graph;
	}

	private void collectSCC(String airport, HashMap<String, List<Flight>> transpose, Set<String> visited, List<String> component) {
		visited.add(airport);
		component.add(airport);

		for (Flight flight : transpose.get(airport)) {
			if (!visited.contains(flight.destination)) {
				collectSCC(flight.destination, transpose, visited, component);
			}
		}
	}

	// Question 5
	public int earliestArrival(String A, String B, int t0, int k) {
		// DONE
		if (A.equals(B)){
			return t0;
		}
		int n = this.airports.size();
		int m = this.flights.size();
		HashMap<String, Integer> mapping = new HashMap<>(n*2);
		int index = 0;
		for (String airport : this.airports.keySet()){
			mapping.put(airport, index);
			index += 1;
		}
		int start = mapping.get(A);
		int target = mapping.get(B);
		int[] to = new int[m];
		int[] dep = new int[m];
		int[] arr = new int[m];
		List<List<Integer>> adj = new ArrayList<>(n);
		for (int i = 0; i < n; i++){
			adj.add(new ArrayList<>());
		}
		int edgeIndex = 0;
		for (Flight f : this.flights){
			if (f.departure < t0){
				continue;
			}
			int u = mapping.get(f.origin);
			int v = mapping.get(f.destination);
			to[edgeIndex] = v;
			dep[edgeIndex] = f.departure;
			arr[edgeIndex] = f.arrival();
			adj.get(u).add(edgeIndex);
			edgeIndex += 1;
		}
		int[] earliest = new int[n];
		Arrays.fill(earliest, Integer.MAX_VALUE);
		earliest[start] = t0;

		PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
		pq.add(new int[]{start, t0});
		while (!pq.isEmpty()){
			int[] top = pq.poll();
			int u = top[0];
			int time = top[1];
			if (time > earliest[u]){
				continue;
			}

			if (u == target){
				return time;
			}
			int readyTime;
			if (u == start){
				readyTime = time;
			}
			else{
				readyTime = time+k;
			}

			for (int e : adj.get(u)){
				if (dep[e] < readyTime){
					continue;
				}
				int v = to[e];
				int nextTime = arr[e];
				if (nextTime < earliest[v]){
					earliest[v] = nextTime;
					pq.add(new int[]{v, nextTime});
				}
			}

		}

		return -1;
	}

	// Question 6
	public int maxStudents(String A, String B, int s) {
		// TODO
		// Residual graph
		if (s == 0){
			return 0;
		}
		HashMap<String, Integer> mapping = new HashMap<>();
		int index = 0;
		for (String i : this.airports.keySet()){
			mapping.put(i, index);
			index +=1;
		}
		int[] from = new int[2*this.flights.size()];
		int[] to = new int[2*this.flights.size()];
		long[] capacity = new long[2*this.flights.size()];

		int source = mapping.get(A);
		int sink = mapping.get(B);

		List<List<Integer>> adjacencyList = new ArrayList<>();
		for (int i = 0; i < this.airports.size(); i++) {
			adjacencyList.add(new ArrayList<>());
		}

		int edgeIndex = 0;
		for (Flight f: this.flights){
			int u = mapping.get(f.origin);
			int v = mapping.get(f.destination);
			if (u == v){
				continue;
			}
			// forward arc
			from[edgeIndex] = u;
			to[edgeIndex] = v;
			capacity[edgeIndex] = f.capacity;
			adjacencyList.get(u).add(edgeIndex);

			// backward arc
			from[edgeIndex+1] = v;
			to[edgeIndex+1] = u;
			capacity[edgeIndex+1] = 0;
			adjacencyList.get(v).add(edgeIndex+1);

			// move index
			edgeIndex += 2;
		}

		long totalFlow = 0;
		while (totalFlow < s){
			int[] parentEdge = new int[this.airports.size()];
			Arrays.fill(parentEdge, -1);
			Queue<Integer> queue = new ArrayDeque<>();
			queue.add(source);
			while (!queue.isEmpty() && parentEdge[sink] == -1){
				int u = queue.poll();
				for (int e : adjacencyList.get(u)){
					if (capacity[e] > 0 && to[e] != source && parentEdge[to[e]]==-1){
						parentEdge[to[e]] = e;
						queue.add(to[e]);
						if (to[e] == sink){
							break;
						}
					}
				}
			}
			if (parentEdge[sink] == -1){
				break;
			}
			long bottleneck = s - totalFlow;
			int v = sink;
			while (v != source){
				int e = parentEdge[v];
				bottleneck = Math.min(bottleneck, capacity[e]);
				v = from[e];
			}
			v = sink;
			while (v != source){
				int e = parentEdge[v];
				int reverseEdge;
				if (e%2 == 0){
					reverseEdge = e+1;
				}
				else{
					reverseEdge = e-1;
				}
				capacity[e] -= bottleneck;
				capacity[reverseEdge] += bottleneck;
				v = from[e];
			}
			totalFlow += bottleneck;
		}

		return (int) totalFlow;
	}

	// Question 7
	public int bestCrewLoop(String home, int k) {
		// DONE
		List<Flight> flightsInOrderOfDeparture = new ArrayList<>(this.flights);
		flightsInOrderOfDeparture.sort(Comparator.comparingInt(flight -> flight.departure));

		int n = this.airports.size();
		HashMap<String, Integer> mapping = new HashMap<>(n*2);
		int index = 0;
		for (String airport : this.airports.keySet()){
			mapping.put(airport, index);
			index += 1;
		}
		int homeId = mapping.get(home);
		int[] bestAt = new int[n];
		Arrays.fill(bestAt, Integer.MIN_VALUE);
		PriorityQueue<int[]> pending = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

		int best = 0;
		for (int i=0; i<this.flights.size(); i++){
			Flight cur = flightsInOrderOfDeparture.get(i);
			while (!pending.isEmpty() && pending.peek()[0] <= cur.departure){
				int[] done = pending.poll();
				int airportId = done[1];
				int profit = done[2];
				bestAt[airportId] = Math.max(bestAt[airportId], profit);
			}
			int originId = mapping.get(cur.origin);
			int destId = mapping.get(cur.destination);
			int startProfit = bestAt[originId];
			if (originId == homeId){
				startProfit = Math.max(startProfit, 0);
			}
			if (startProfit != Integer.MIN_VALUE){
				int totalProfit = startProfit + cur.profit;
				pending.add(new int[]{cur.arrival() + k, destId, totalProfit});
				if (destId == homeId){
					best = Math.max(best, totalProfit);
				}
			}
		}


		return best;
	}
}

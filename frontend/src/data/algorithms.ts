export const algorithms = [
  {
    id: 'bfs',
    label: 'BFS',
    supportsBidirectional: true,
    name: 'Breadth-first search',
    description:
      'Explores in rings: every cell 1 step away, then every cell 2 steps away, and so on, using a queue. It finds the path with the fewest moves, but ignores terrain and height, so that path is not always the cheapest.',
    bidirectionalNote:
      'From both ends, BFS joins the halves where the combined cost is lowest, so on mixed ground or hills the path may not have the fewest moves.',
  },
  {
    id: 'dfs',
    label: 'DFS',
    supportsBidirectional: false,
    name: 'Depth-first search',
    description:
      'Follows one direction as far as it can using a stack, and only backs up at dead ends. It is quick to write and uses little memory, but the path it finds is usually not the shortest, and it ignores terrain and height.',
  },
  {
    id: 'astar',
    label: 'A*',
    supportsBidirectional: true,
    name: 'A* search',
    description:
      'Like Dijkstra, but each step also adds a guess of the remaining cost to the end: the Manhattan distance times the cheapest single move on the map (walking downhill can be cheaper than flat ground). That pull toward the goal means far fewer cells are explored, and the path is still the cheapest as long as the guess never overestimates.',
    bidirectionalNote:
      'A* already heads straight for the end, so searching from both ends usually visits more cells, not fewer. The path is still the cheapest.',
  },
  {
    id: 'dijkstra',
    label: 'Dijkstra',
    supportsBidirectional: true,
    name: 'Dijkstra',
    description:
      'Starts with distance 0 at the start and infinity everywhere else, then keeps visiting the unvisited cell with the smallest known distance and updating its neighbours. It always finds the cheapest path, so it walks around sand, mud or hills when that costs less effort.',
  },
] as const
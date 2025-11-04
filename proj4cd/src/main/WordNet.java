package main;

import edu.princeton.cs.algs4.In;

import java.util.*;

public class WordNet {
    private Map<Node, List<Node>> adjacency;
    private Map<Integer, Node> idToNode;
    private Map<String, List<Integer>> wordToID = new HashMap<>();

    public WordNet(String synsetFileName, String hyponymFileName, String wordHistoryFile, String yearHistoryFile) {
        adjacency = new HashMap<Node, List<Node>>();
        idToNode = new HashMap<Integer, Node>();

        In synsetIn = new In(synsetFileName);
        while (synsetIn.hasNextLine()) {
            String line = synsetIn.readLine();
            String[] parts = line.split(",");
            int synsetID = Integer.parseInt(parts[0]);
            List<String> synonyms = Arrays.asList(parts[1].split("\\s"));
            String definition = parts[2];

            Node node = new Node(synsetID, synonyms, definition);
            addNode(node);
            idToNode.put(synsetID, node);

            for (String word : synonyms) {
                if (!wordToID.containsKey(word)) {
                    List<Integer> ids = new ArrayList<>();
                    ids.add(synsetID);
                    wordToID.put(word, ids);
                } else {
                    wordToID.get(word).add(synsetID);
                }
            }
        }

        In hyponymIn = new In(hyponymFileName);
        while (hyponymIn.hasNextLine()) {
            String line = hyponymIn.readLine();
            String[] parts = line.split(",");
            int synsetID = Integer.parseInt(parts[0]);
            Node node = idToNode.get(synsetID);

            for (int i = 1; i < parts.length; i++) {
                int hyponymID = Integer.parseInt(parts[i]);
                Node hyponymNode = idToNode.get(hyponymID);
                addEdge(node, hyponymNode);
            }
        }
    }

    public void addNode(Node n) {
        if (!adjacency.containsKey(n)) {
            adjacency.put(n, new ArrayList<>());
        }
    }

    public void addEdge(Node word, Node hyponym) {
        adjacency.get(word).add(hyponym);
    }

    private void traverseGraph(SortedSet<String> hyponyms, List<Node> visited, Node node) {
        if (visited.contains(node)) {
            return;
        } else {
            hyponyms.addAll(node.synonyms);
            for (Node neighboringNode : adjacency.get(node)) {
                traverseGraph(hyponyms, visited, neighboringNode);
            }
        }
    }

    public void traverseGraph(SortedSet<String> hyponyms, Node node) {
        List<Node> visited = new ArrayList<>();
        traverseGraph(hyponyms, visited, node);
    }

    public SortedSet<String> findHyponyms(String word) {
        List<Integer> synsetIDs = wordToID.get(word);
        List<Node> synsetNodes = new ArrayList<>();
        SortedSet<String> result = new TreeSet<>();
        if (synsetIDs != null) {
            for (Integer id : synsetIDs) {
                synsetNodes.add(idToNode.get(id));
            }
            for (Node node : synsetNodes) {
                traverseGraph(result, node);
            }
        }
        return result;
    }

    public SortedSet<String> handleList(List<String> words) {
        SortedSet<String> result = new TreeSet<>();
        List<SortedSet<String>> hyponymList = new ArrayList<>();
        for (String word : words) {
            SortedSet<String> hyponyms = findHyponyms(word);
            result.addAll(hyponyms);
            hyponymList.add(hyponyms);
        }
        for (SortedSet<String> hyponyms : hyponymList) {
            result.retainAll(hyponyms);
        }
        return result;
    }
}

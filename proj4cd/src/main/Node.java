package main;

import java.util.ArrayList;
import java.util.List;

public class Node {
    int synsetID;
    List<String> synonyms;
    String definition;
    List<Integer> hyponymIDs;

    public Node(int id, List<String> synonyms, String definition) {
        synsetID = id;
        this.synonyms = synonyms;
        this.definition = definition;
        this.hyponymIDs = new ArrayList<>();
    }

    public Node(int id, List<String> synonyms, String definition, List<Integer> hyponymIDs) {
        synsetID = id;
        this.synonyms = synonyms;
        this.definition = definition;
        this.hyponymIDs = hyponymIDs;
    }
}

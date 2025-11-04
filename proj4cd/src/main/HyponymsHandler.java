package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;

import java.util.*;

public class HyponymsHandler extends NgordnetQueryHandler {
    private WordNet wordData;
    private NGramMap ngramMap;

    public HyponymsHandler(WordNet graph) {
        this.wordData = graph;
    }

    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();
        int k = q.k();
        int startYear = q.startYear();
        int endYear = q.endYear();

        SortedSet<String> hyponyms = wordData.handleList(words);
        if (hyponyms.isEmpty()) {
            return "[]";
        }

        if (k == 0) {
            StringBuilder response = new StringBuilder("[");
            for (String hyponym : hyponyms) {
                response.append(hyponym).append(", ");
            }
            response.setLength(response.length() - 2);
            response.append("]");
            return response.toString();
        }

        Map<String, Double> wordCounts = new HashMap<>();

        for (String hyponym: hyponyms) {
            double totalCount = 0.0;
            TreeMap<Integer, Double> history = ngramMap.countHistory(hyponym, startYear, endYear);

            if (history != null && !history.isEmpty()) {
                for (Double count : history.values()) {
                    totalCount += count;
                }
            }

            if (totalCount > 0) {
                wordCounts.put(hyponym, totalCount);
            }
        }

        if (wordCounts.isEmpty()) {
            return "[]";
        }

        List<Map.Entry<String, Double>> sortedEntries = new ArrayList<>(wordCounts.entrySet());
        sortedEntries.sort((a, b) -> {
            int countComparison = Double.compare(b.getValue(), a.getValue());
            if (countComparison != 0) {
                return countComparison;
            }
            return a.getKey().compareTo(b.getKey());
        });

        List<String> topK = new ArrayList<>();
        for (int i = 0; i < Math.min(k, sortedEntries.size()); i++) {
            topK.add(sortedEntries.get(i).getKey());
        }

        Collections.sort(topK);

        StringBuilder response = new StringBuilder("[");
        for (int i = 0; i < topK.size(); i++) {
            response.append(topK.get(i));
            if (i < topK.size() - 1) {
                response.append(", ");
            }
        }
        response.append("]");
        return response.toString();
    }
}

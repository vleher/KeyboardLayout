package com.lostsaloon.keyboard;

import com.lostsaloon.keyboard.ergodox.EngramLayout;
import com.lostsaloon.keyboard.ergodox.ErgodoxEZ;
import com.lostsaloon.keyboard.ergodox.MyErgodox;
import com.lostsaloon.keyboard.ergodox.NewErgodox;
import com.lostsaloon.keyboard.key.ErgodoxKey;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LayoutAnalyzer {
    private final Logger logger = LogManager.getLogger();

    public static void main(String[] args) throws ConfigurationException, IOException {
        LayoutAnalyzer layoutAnalyzer = new LayoutAnalyzer();
        layoutAnalyzer.run();
    }

    public void run() throws ConfigurationException, IOException {
        // Analyze input data
        AnalyzeInputData analyzeInputData = new AnalyzeInputData();
        analyzeInputData.run();
        Map<String, Integer> countDB = analyzeInputData.getCountDB();

        // Generate layout using the divide method
        List<Entry<String, Integer>> trainingSet = analyzeInputData.getTrainingData(countDB, 2, 9, 1);
        trainingSet.stream()
                .sorted(Collections.reverseOrder(Entry.comparingByValue()))
                .limit(250)
                .forEach(entry -> logger.info("{} : " + "{}", entry.getKey(), entry.getValue()));
        List<Entry<String, Integer>> testingSet = analyzeInputData.getTestingData();

        List<ErgodoxEZ> keyboardList = new ArrayList<>();
        keyboardList.add(new MyErgodox());
        // keyboardList.add(new SoulLayout());
        keyboardList.add(new EngramLayout());
        // keyboardList.add(new HalmakLayout());
        // keyboardList.add(new ColmakLayout());
        keyboardList.add(new NewErgodox());
        // keyboardList.add(new FlynnLayout());
        // keyboardList.add(new MTGAPLayout());

        // ErgodoxEZ prioKeyboard = generateKBbyPriority("Prio", trainingSet);
        // keyboardList.add(prioKeyboard);

        // generateKBbyDivision("Divi", trainingSet);

        keyboardList.forEach(kb -> logger.info("{}", kb));

        // analyzeLayout(filterTestingSet(trainingSet, 2), keyboardList, "2-trai");
        // analyzeLayout(filterTestingSet(trainingSet, 3), keyboardList, "3-trai");

        // analyzeLayout(filterTestingSet(testingSet, 2), keyboardList, "2-gram");
        // analyzeLayout(filterTestingSet(testingSet, 3), keyboardList, "3-gram");
        // analyzeLayout(filterTestingSet(testingSet, 4), keyboardList, "4-gram");
        // analyzeLayout(filterTestingSet(testingSet, 5), keyboardList, "5-gram");
        // analyzeLayout(filterTestingSet(testingSet, 6), keyboardList, "6-gram");
        analyzeLayout(testingSet, keyboardList, "all");
    }

    private void analyzeLayout(List<Entry<String, Integer>> testingSet, List<ErgodoxEZ> keyboardList,
            String identifier) {
        Map<String, Double> difficultyStats = new ConcurrentHashMap<>();
        Map<String, Double> sameRowStats = new ConcurrentHashMap<>();
        Map<String, Double> costStats = new ConcurrentHashMap<>();
        Map<String, Double> handUsageStats = new ConcurrentHashMap<>();

        keyboardList.forEach(kb -> {
            Map<Entry<String, Integer>, EntryStats> dList = new HashMap<>();
            testingSet.forEach(entry -> {
                EntryStats entryStats = new EntryStats();
                String key = entry.getKey();
                double d = computeDifficulty(key, kb);
                entryStats.setDifficulty(d / key.length());
                difficultyStats.put(kb.getName(),
                        difficultyStats.getOrDefault(kb.getName(), 0.0) + (d * entry.getValue()));

                if (isAllSameRow(key, kb)) {
                    sameRowStats.put(kb.getName(), sameRowStats.getOrDefault(kb.getName(), 0.0) + 1);
                    entryStats.setSameRow(true);
                }
                double h = computeAltHandUse(key, kb);
                handUsageStats.put(kb.getName(), handUsageStats.getOrDefault(kb.getName(), 0.0) + h);
                entryStats.setHandUsage(h);

                double c = computeCost(key, kb);
                entryStats.setCost(c / key.length());
                costStats.put(kb.getName(), costStats.getOrDefault(kb.getName(), 0.0) + c * entry.getValue());

                entryStats.setCount(entry.getValue());
                dList.put(entry, entryStats);
            });

            dList.entrySet()
                    .stream()
                    .sorted((e, t) -> {
                        EntryStats evalue = e.getValue();
                        double v = evalue.getCost() * evalue.getDifficulty() * evalue.getCount();
                        EntryStats tValue = t.getValue();
                        double v1 = tValue.getCost() * tValue.getDifficulty() * tValue.getCount();
                        return Double.compare(v, v1) * -1;
                    })
                    .limit(15)
                    .forEach(entry -> {
                        logger.info("{}:: {} => {}", kb.getName(), entry.getKey()
                                .getKey(), entry.getValue());
                    });
            logger.info("");
        });

        // calculate finger usage
        keyboardList.forEach(kb -> {
            int[] fingerCount = new int[4];
            testingSet.forEach(entry -> {
                char[] chars = entry.getKey()
                        .toCharArray();
                for (char c : chars) {
                    ErgodoxKey key = kb.getKey(c);
                    if (key != null) {
                        fingerCount[key.getFinger()]++;
                    }
                }
            });
            int total = 0;
            for (int i = 0; i < fingerCount.length; i++) {
                total += fingerCount[i];
            }
            double[] percentUsage = new double[4];
            for (int i = 0; i < percentUsage.length; i++) {
                percentUsage[i] = fingerCount[i] / total;
            }
            logger.info("{}:: {} {}", kb.getName(), fingerCount, percentUsage);
        });

        Map<String, Double> totalStats = new ConcurrentHashMap<>();
        keyboardList.parallelStream()
                .forEach(kb -> {
                    Double d = difficultyStats.getOrDefault(kb.getName(), 0.0) / testingSet.size();
                    Double h = sameRowStats.getOrDefault(kb.getName(), 0.0) * 100 / testingSet.size();
                    Double c = costStats.getOrDefault(kb.getName(), 0.0) / testingSet.size();

                    Double t = d * c;
                    totalStats.put(kb.getName(), t);
                });

        totalStats.entrySet()
                .stream()
                .sorted(Entry.comparingByValue())
                .forEach(entry -> {
                    logger.info("{}::[{}] AltHand: {} SameRow:{} Difficulty:{} Cost:{} for {} words. Total: {}",
                            entry.getKey(),
                            identifier, handUsageStats.getOrDefault(entry.getKey(), 0.0) / testingSet.size(),
                            sameRowStats.getOrDefault(entry.getKey(), 0.0) * 100 / testingSet.size(),
                            difficultyStats.getOrDefault(entry.getKey(), 0.0) / testingSet.size(),
                            costStats.getOrDefault(entry.getKey(), 0.0) / testingSet.size(), testingSet.size(),
                            entry.getValue());
                });
        logger.info("");
    }

    private Integer computeDifficulty(String key, ErgodoxEZ keyboard) {
        char[] chars = key.toCharArray();
        Integer difficulty = 0;
        for (char c : chars) {
            ErgodoxKey ergodoxKey = keyboard.getKey(c);
            if (ergodoxKey != null) {
                difficulty += ergodoxKey.getDifficulty();
            }
        }
        return difficulty;
    }

    private boolean isAllSameRow(String s, ErgodoxEZ keyboard) {
        char[] chars = s.toCharArray();
        Integer prevRow = null;
        for (char c : chars) {
            ErgodoxKey key = keyboard.getKey(c);
            if (key == null) {
                logger.debug("'{}' has a null value in keyboard {} ", c, keyboard.getName());
            }
            if (key != null && prevRow == null) {
                prevRow = key.getRow();
            }
            if (key == null || !key.getRow()
                    .equals(prevRow)) {
                return false;
            }
        }

        return true;
    }

    private double computeAltHandUse(String word, ErgodoxEZ keyboard) {
        char[] chars = word.toCharArray();
        Integer prevHand = null;
        double cost = 0.0;
        for (char c : chars) {
            ErgodoxKey key = keyboard.getKey(c);
            if (key == null) {
                logger.debug("'{}' has a null value in keyboard {} ", c, keyboard.getName());
            } else {
                if (prevHand != null) {
                    if (key.getHand()
                            .equals(prevHand)) {
                        cost += 1;
                    }
                }
            }
            if (key != null) {
                prevHand = key.getHand();
            }
        }
        return cost / chars.length;
    }

    private Double computeCost(String key, ErgodoxEZ keyboard) {
        char[] chars = key.toCharArray();
        double cost = 0.0;
        ErgodoxKey prevKey = null;
        for (char c : chars) {
            ErgodoxKey ergodoxKey = keyboard.getKey(c);
            if (ergodoxKey == null) {
                logger.debug("{} is null", c);
            }
            if (ergodoxKey != null && prevKey != null) {
                Integer hand = ergodoxKey.getHand();
                Integer finger = ergodoxKey.getFinger();
                if (hand.equals(prevKey.getHand())) {
                    // Same hand, alternating hand is better
                    cost += 1.0;
                    if (finger.equals(prevKey.getFinger()) && !ergodoxKey.getPrimaryKey()
                            .equals(prevKey.getPrimaryKey())) {
                        // Same finger on the same hand and different key
                        cost += 2.0;
                    } else if (finger > prevKey.getFinger()) {
                        // outward roll on the same hand
                        cost += 1.0;
                    } else if (finger < prevKey.getFinger()) {
                        // Inward roll
                        cost -= 1.0;
                        if (prevKey.getFinger() - finger == 1)
                        // inward roll on consecutive fingers
                        {
                            cost -= 0.25;
                        }
                    }
                    if (!ergodoxKey.getRow()
                            .equals(prevKey.getRow())) {
                        // Row jump on the same hand
                        cost += 1.0;
                    }
                }
            }
            prevKey = ergodoxKey;
        }
        logger.debug("{}:: Cost of {} is {} ", keyboard.getName(), key, cost);
        return cost;
    }

    private String divideAndArrange(List<Entry<String, Integer>> trainingSet, Set<Character> characterList,
            String divider) {
        Map<Character, Integer> firstBucket = new HashMap<>();
        Map<Character, Integer> secondBucket = new HashMap<>();

        List<Entry<String, Integer>> entryList = trainingSet.stream()
                .filter(entry -> {
                    char[] chars = entry.getKey()
                            .toCharArray();
                    return chars[0] != chars[1];
                })
                .filter(entry -> {
                    char[] chars = entry.getKey()
                            .toCharArray();
                    for (int i = 0; i < chars.length; i++) {
                        if (!characterList.contains(chars[i])) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
        characterList.forEach(character -> {
            firstBucket.put(character, 0);
            secondBucket.put(character, 0);
        });

        if (entryList.isEmpty()) {
            logger.debug("{}", characterList);
            return firstBucket.entrySet()
                    .toString();
        }

        entryList.forEach(entry -> {
            logger.debug("Processing {}", entry);
            char[] chars = entry.getKey()
                    .toCharArray();
            for (int i = 0; i < chars.length; i++) {
                if (characterList.contains(chars[i])) {
                    if (i % 2 == 0) {
                        Integer v = firstBucket.getOrDefault(chars[i], 0);
                        firstBucket.put(chars[i], v + entry.getValue());
                    } else {
                        Integer v = secondBucket.getOrDefault(chars[i], 0);
                        secondBucket.put(chars[i], v + entry.getValue());
                    }
                }
            }
        });
        logger.debug("First: {}", firstBucket);
        logger.debug("Secon: {}", secondBucket);

        firstBucket.forEach((key, value) -> {
            Integer sc = secondBucket.getOrDefault(key, 0);
            if (sc < value) {
                secondBucket.remove(key);
            }
        });
        secondBucket.forEach((key, value) -> {
            Integer fc = firstBucket.getOrDefault(key, 0);
            if (fc <= value) {
                firstBucket.remove(key);
            }
        });

        String fs = firstBucket.toString();
        if (firstBucket.size() > 1) {
            fs = divideAndArrange(trainingSet, firstBucket.keySet(), divider + "|");
        }

        String ss = secondBucket.toString();
        if (secondBucket.size() > 1) {
            ss = divideAndArrange(trainingSet, secondBucket.keySet(), divider + "|");
        }
        logger.info("First: {} {}", divider, firstBucket);
        logger.info("Secon: {} {}", divider, secondBucket);
        logger.info("{}  {}", fs, ss);
        return fs + " " + divider + " " + ss;
    }

    private List<Entry<String, Integer>> filterTestingSet(List<Entry<String, Integer>> testingSet, int length) {
        return testingSet.stream()
                .filter(entry -> entry.getKey()
                        .length() == length)
                .collect(Collectors.toList());
    }

    private ErgodoxEZ generateKBbyDivision(String name, List<Entry<String, Integer>> trainingSet) {
        ErgodoxEZ ergodoxEZ = new ErgodoxEZ(name);
        Set<Character> characterList = new HashSet<>();
        trainingSet.forEach(entry -> {
		        entry.getKey().chars().forEach(c->characterList.add((char)c));
        });
        String s = divideAndArrange(trainingSet, characterList, "|");
        logger.info("{}", s);

        return ergodoxEZ;
    }

    private ErgodoxEZ generateKBbyPriority(String name, List<Entry<String, Integer>> trainingSet) {
        ErgodoxEZ ergodoxEZ = new ErgodoxEZ(name);

        trainingSet.forEach(entry -> {
            char[] chars = entry.getKey()
                    .toCharArray();
            for (char c : chars) {
                ErgodoxKey key = ergodoxEZ.getKey(c);
                if (key == null) {

                    key = ergodoxEZ.getNextKeyByDifficulty();
                    logger.debug("Assigning {} to key {}", c, key);
                    if (Character.isLetter(c)) {
                        key.setPrimaryKey(Character.toString(c)
                                .toLowerCase());
                        key.setSecondaryKey(Character.toString(c)
                                .toUpperCase());
                    } else {
                        if (key.getPrimaryKey() == null) {
                            key.setPrimaryKey(Character.toString(c));
                        } else {
                            key.setSecondaryKey(Character.toString(c));
                        }
                    }
                }
            }
        });
        return ergodoxEZ;
    }
}

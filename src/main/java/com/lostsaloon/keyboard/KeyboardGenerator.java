package com.lostsaloon.keyboard;

import com.lostsaloon.keyboard.impl.EngramKeyboard;
import com.lostsaloon.keyboard.impl.GenericKeyboard;
import com.lostsaloon.keyboard.impl.HalmakKeyboard;
import com.lostsaloon.keyboard.impl.My1Keyboard;
import com.lostsaloon.keyboard.impl.My2Keyboard;
import com.lostsaloon.keyboard.impl.MyKeyboard;
import com.lostsaloon.keyboard.impl.SoulKeyboard;
import com.lostsaloon.keyboard.key.GenericKey;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class KeyboardGenerator {
  private final Logger logger = LogManager.getLogger();

  public KeyboardGenerator() {
  }

  public static void main(String[] args) throws ConfigurationException, IOException {
    KeyboardGenerator keyboardGenerator = new KeyboardGenerator();
    keyboardGenerator.run();
  }

  public Double computeCost(String key, Keyboard keyboard) {
    if (key.length() < 2) {
      double l = (getFingerCost(key, keyboard) + getRowCost(key, keyboard));
      logger.debug("[{}] Cost of '{}' is {}", keyboard.getName(), key, l);
      return l;
    }
    int size = key.length() / 2;
    double l = ((computeCost(key.substring(0, size), keyboard) + computeCost(key.substring(size), keyboard)) + (computeMovementCost(
        key.substring(0, size), key.substring(size), keyboard)));
    logger.debug("[{}] Cost of '{}' is {}", keyboard.getName(), key, l);
    return l;
  }

  private Long computeMovementCost(String first, String second, Keyboard keyboard) {
    long cost = 0L;
    String firstChar = first.substring(first.length() - 1);
    String secondChar = second.substring(0, 1);

    GenericKey firstKey = keyboard.getKey(firstChar, null);
    GenericKey secKey = keyboard.getKey(secondChar, null);

    if (firstKey == null || secKey == null) {
      return cost;
    }

    if (!firstKey.getHand()
                 .equals(secKey.getHand())) {
      // No movement cost if hand changed
      return cost;
    }
    if (firstKey.getPrimaryKey()
                .equals(secKey.getPrimaryKey())) {
      // No cost if it is a double or repeating letter
      return cost;
    }

    if (!firstKey.getRow()
                 .equals(secKey.getRow())) {
      // cost of changing row on the same hand
      cost += firstKey.getRow() + secKey.getRow();

      if (firstKey.getFinger()
                  .equals(secKey.getFinger())) {
        // additional penalty if the same finger is used
        cost += firstKey.getFinger() + 3;
      }
    } else {
      // Same Row, roll in towards middle is preferred in most cases
      cost += Math.max(0, secKey.getFinger() - firstKey.getFinger());
    }
    logger.debug("[{}] Movement Cost for {} => {} is {} ", keyboard.getName(), first, second, cost);
    return cost;
  }

  private void generateKeyboardDivideMethod(List<Entry<String, Integer>> trainingSet, Keyboard keyboard) {
    Map<String, GenericKey> keyMap = new HashMap<>();
    AtomicInteger hand = new AtomicInteger();
    trainingSet.forEach(entry -> {
      // Divide keys into two left/right based on order in data entry
      char[] chars = entry.getKey()
                          .toCharArray();
      for (int i = 0; i < chars.length; i++) {
        GenericKey key = keyMap.get("" + chars[i]);
        if (key == null) {
          key = new GenericKey("" + chars[i]);
          keyMap.put("" + chars[i], key);
        }
        if (hand.get() % 2 == 0) {
          key.setLeftCount(key.getLeftCount() + entry.getValue());
        } else {
          key.setRightCount(key.getRightCount() + entry.getValue());
        }
      }
      hand.getAndIncrement();
      logger.debug("String: {} Count: {}  ", entry.getKey(), entry.getValue());
    });

    keyMap.forEach((key1, key) -> {
      logger.debug("{} : {} {}", key.getPrimaryKey(), key.getLeftCount(), key.getRightCount());
      if (key.getLeftCount() > key.getRightCount()) {
        key.setRightCount(0);
      } else {
        key.setLeftCount(0);
      }
    });

    keyMap.values()
          .stream()
          .filter(stringKeyEntry -> stringKeyEntry.getLeftCount() > 0)
          .sorted(Comparator.comparing(GenericKey::getLeftCount)
                            .reversed())
          .forEach(key -> {
            logger.info("{} : {} {}", key.getPrimaryKey(), key.getLeftCount(), key.getRightCount());
            keyboard.getKey(key.getPrimaryKey(), 0);
          });
    keyMap.values()
          .stream()
          .filter(stringKeyEntry -> stringKeyEntry.getRightCount() > 0)
          .sorted(Comparator.comparing(GenericKey::getRightCount)
                            .reversed())
          .forEach(key -> {
            logger.info("{} : {} {}", key.getPrimaryKey(), key.getLeftCount(), key.getRightCount());
            keyboard.getKey(key.getPrimaryKey(), 1);
          });
  }

  private void generateKeyboardPriorityMethod(List<Entry<String, Integer>> trainingSet, Keyboard keyboardPriority) {
    trainingSet.forEach(entry -> {
      char[] chars = entry.getKey()
                          .toCharArray();
      for (char c : chars) {
        GenericKey key = keyboardPriority.getKey(c);
      }
    });
  }

  private Integer getFingerCost(String keyString, Keyboard keyboard) {
    GenericKey key = keyboard.getKey(keyString, null);
    if (key != null) {
      if (key.getFinger() == 3) {
        if (key.getRow() == 1) {
          return key.getFinger() + 3;
        }
      }
      if (key.getFinger() > 3) {
        return key.getFinger() + 1;
      }
      return key.getFinger();
    }
    return 0;
  }

  private Integer getRowCost(String keyString, Keyboard keyboard) {
    GenericKey key = keyboard.getKey(keyString, null);
    if (key != null) {
      return key.getRow() * 2;
    }
    return 0;
  }

  private boolean isAllHomeRow(String s, Keyboard keyboard) {
    char[] chars = s.toCharArray();
    for (char c : chars) {
      GenericKey key = keyboard.getKey(c);
      if (key == null) {
        logger.debug("{} has a null value in keyboard {} ", c, keyboard.getName());
      }
      if (key == null || key.getRow() != 0 || key.getFinger() > 4) {
        return false;
      }
    }

    return true;
  }

  private void printStat(List<Entry<String, Integer>> dataSet, List<Keyboard> keyboards, int min, int max) {
    Map<String, Double> stats = new HashMap<>();
    Map<String, Integer> homeRow = new HashMap<>();
    keyboards.forEach(keyboard -> {
      stats.put(keyboard.getName(), 0.0);
      homeRow.put(keyboard.getName(), 0);
    });
    int limit = 100000;
    List<Entry<String, Integer>> list = dataSet.stream()
                                               .filter(entry -> entry.getKey()
                                                                     .length() >= min)
                                               .filter(entry -> entry.getKey()
                                                                     .length() <= max)
                                               .limit(limit)
                                               .collect(Collectors.toList());
    list.forEach(entry -> {
      String s = entry.getKey();
      keyboards.forEach(keyboard -> {
        Double cost = computeCost(s, keyboard) * entry.getValue();
        stats.put(keyboard.getName(), stats.get(keyboard.getName()) + cost);
        logger.debug("{} : {} : {}", s, keyboard.getName(), cost);
      });
    });

    list.forEach(entry -> {
      String s = entry.getKey();
      keyboards.forEach(keyboard -> {
        if (isAllHomeRow(s, keyboard)) {
          homeRow.put(keyboard.getName(), homeRow.get(keyboard.getName()) + 1);
          logger.debug("{} is all in the home row in keyboard {} : {}", s, keyboard.getName(), homeRow.get(keyboard.getName()));
        }
      });
    });

    stats.entrySet()
         .stream()
         .sorted(Entry.comparingByValue())
         .forEach(k -> {
           logger.info("{} : {} {} [{}] : {} : {}", k.getKey(), min, max, list.size(), k.getValue() / list.size(),
                       ((double) homeRow.get(k.getKey()) * 100 / list.size()));
         });

    logger.info("    ");
  }

  private void run() throws ConfigurationException, IOException {
    // Analyze input data
    AnalyzeInputData analyzeInputData = new AnalyzeInputData();
    analyzeInputData.run();
    Map<String, Integer> countDB = analyzeInputData.getCountDB();

    // Generate layout using the divide method

    List<Entry<String, Integer>> trainingSet = analyzeInputData.getTrainingData(countDB, 1, 10, 1);
    List<Entry<String, Integer>> testingSet = analyzeInputData.getTestingData();

    Keyboard keyboardDivide = new GenericKeyboard("Div");
    generateKeyboardDivideMethod(trainingSet, keyboardDivide);

    // Generate layout using the priority method
    Keyboard keyboardPriority = new GenericKeyboard("Prio");
    generateKeyboardPriorityMethod(trainingSet, keyboardPriority);

    Keyboard engramKeyboard = new EngramKeyboard();
    Keyboard myKeyboard = new MyKeyboard();
    Keyboard soulKeyboard = new SoulKeyboard();
    HalmakKeyboard halmakKeyboard = new HalmakKeyboard();
    My1Keyboard my1Keyboard = new My1Keyboard();
    My2Keyboard my2Keyboard = new My2Keyboard();

    final List<Keyboard> keyboardList = Arrays.asList(keyboardDivide, keyboardPriority, engramKeyboard, soulKeyboard,
                                                      halmakKeyboard, myKeyboard/*, my1Keyboard, my2Keyboard*/);

    keyboardList.forEach(keyboard -> {
      logger.info("{}", keyboard);
      testKeyboard(testingSet, keyboard);
    });

    printStat(testingSet, keyboardList, 2, 2);
    printStat(testingSet, keyboardList, 3, 3);
    printStat(testingSet, keyboardList, 5, 5);
    printStat(testingSet, keyboardList, 2, 5);
    printStat(testingSet, keyboardList, 6, 10);
    printStat(testingSet, keyboardList, 1, 10);
  }

  private void testKeyboard(List<Entry<String, Integer>> testingSet, Keyboard keyboard) {
    final AtomicReference<Double> currentValue = new AtomicReference<>();
    currentValue.set(0.0);
    testingSet.forEach(entry -> {
      final Double cost = computeCost(entry.getKey(), keyboard) * entry.getValue();
      currentValue.updateAndGet(v -> v + cost);
      logger.debug("{} :: String: {} Count: {} Cost: {} Cumulative : {} ", keyboard.getName(), entry.getKey(), entry.getValue(),
                   cost, currentValue);
    });
    logger.info("{}:: Total Cost:{} for {} words", keyboard.getName(), currentValue.get() / 1000000, testingSet.size());
    logger.info("     ");
  }
}

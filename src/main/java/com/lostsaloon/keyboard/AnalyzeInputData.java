package com.lostsaloon.keyboard;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.commons.configuration2.XMLConfiguration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnalyzeInputData {
  private final Logger logger = LogManager.getLogger();

  private final Map<String, Integer> countDB = new HashMap<>();
  private final Map<String, Integer> testDB = new HashMap<>();

  public AnalyzeInputData() {
  }

  public static void main(String[] args) throws IOException, ConfigurationException {
    AnalyzeInputData analyzeInputData = new AnalyzeInputData();
    analyzeInputData.run();
  }

  private void addFiles(ArrayList<File> files, File file) {
    logger.debug("{} is a directory:{} file:{}", file, file.isDirectory(), file.isFile());
    if (file.isFile()) {
      if (validFile(file)) {
        files.add(file);
      }
      return;
    }
    for (final File listFile : Objects.requireNonNull(file.listFiles())) {
      if (listFile.isFile() && validFile(listFile)) {
        files.add(listFile);
      } else if (listFile.isDirectory()) {
        addFiles(files, listFile);
      }
    }
  }

  public Map<String, Integer> getCountDB() {
    return countDB;
  }

  public List<Entry<String, Integer>> getTestingData() {
    return testDB.entrySet()
                 .stream()
                 .sorted(Collections.reverseOrder(Entry.comparingByValue()))
                 .collect(Collectors.toList());
  }

  public List<Entry<String, Integer>> getTrainingData(Map<String, Integer> countDB, int minSize, int maxSize, int minCount) {
    return countDB.entrySet()
                  .stream()
                  .filter(entry -> !entry.getKey()
                                         .contains(" "))
                  .filter(entry -> entry.getKey()
                                        .length() >= minSize)
                  .filter(entry -> entry.getKey()
                                        .length() <= maxSize)
                  .filter(entry -> entry.getValue() >= minCount)
                  .sorted(Collections.reverseOrder(Entry.comparingByValue()))
                  .collect(Collectors.toList());
  }

  public void run() throws ConfigurationException {
    // read files
    XMLConfiguration configuration = new Configurations().xml("config.xml");
    List<Object> directories = configuration.getList("directory");
    logger.debug("Directories :{}", directories);

    final ArrayList<File> files = new ArrayList<>();
    directories.forEach(s -> addFiles(files, new File((String) s)));
    logger.debug("Files :{}", files);

    for (File file : Objects.requireNonNull(files)) {
      List<String> lines = new ArrayList<>();
      try {
        lines = Files.readAllLines(Path.of(file.toURI()));
      } catch (IOException e) {
        logger.error("{} :cannot read.", file.toURI(), e);
      }

      String regex = "(.)*(\\d)(.)*"; // regex to disregard numbers
      Pattern pattern = Pattern.compile(regex);

      if (!lines.isEmpty()) {
        List<String> wordList = lines.stream()
                                     .map(String::toLowerCase)
                                     .map(s -> s.split(" "))
                                     .map(strings -> Arrays.stream(strings)
                                                           .collect(Collectors.toList()))
                                     .flatMap(Collection::stream)
                                     .filter(s -> !pattern.matcher(s)
                                                          .matches())
                                     .map(String::trim)
                                     .collect(Collectors.toList());
        wordList.stream()
                .map(String::toCharArray)
                .forEach(chars -> {
                  LinkedList<Character> characterList = new LinkedList<>();

                  for (char c : chars) {
                    characterList.addFirst(c);
                    String key = "";
                    for (int i = 0; i < 10; i++) {
                      if (characterList.size() > i) {
                        key = characterList.get(i) + key;
                        Integer count = countDB.getOrDefault(key, 0);
                        countDB.put(key, count + 1);
                      }
                    }
                  }
                });

        wordList.forEach(s -> {
          if (s.length() > 0) {
            testDB.put(s, testDB.get(s) == null ? 1 : testDB.get(s) + 1);
          }
        });
      }
    }
  }

  private boolean validFile(File file) {
    String ext = FilenameUtils.getExtension(file.getName());

    List<String> extensions = Arrays.asList("java", "html", "xml", "js", "txt", "sh", "bash_history");
    logger.debug("{} has the extension {}. Valid: {}", file.getName(), ext, extensions.contains(ext));
    return extensions.contains(ext);
  }
}

package com.lostsaloon.keyboard;

import java.io.IOException;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.junit.jupiter.api.Test;

class LayoutAnalyzerTest {
  @Test
  void run() throws ConfigurationException, IOException {
    LayoutAnalyzer layoutAnalyzer = new LayoutAnalyzer();
    layoutAnalyzer.run();
  }
}

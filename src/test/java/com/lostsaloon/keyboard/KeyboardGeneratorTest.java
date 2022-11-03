package com.lostsaloon.keyboard;

import com.lostsaloon.keyboard.impl.EngramKeyboard;
import com.lostsaloon.keyboard.impl.HalmakKeyboard;
import com.lostsaloon.keyboard.impl.MyKeyboard;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class KeyboardGeneratorTest {
  static final List<Keyboard> keyboardList = Arrays.asList(new MyKeyboard(), new EngramKeyboard(), new HalmakKeyboard());
  final KeyboardGenerator keyboardGenerator = new KeyboardGenerator();

  private static Stream<Arguments> computeCost() {
    return Stream.of(Arguments.of("there", keyboardList));
  }

  @ParameterizedTest
  @MethodSource
  void computeCost(String key, List<Keyboard> keyboards) {
    keyboards.forEach(keyboard ->
    keyboardGenerator.computeCost(key, keyboard));
  }
}

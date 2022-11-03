package com.lostsaloon.keyboard.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class My1Keyboard extends GenericKeyboard {

  final char[][] myLayout = new char[][]{
      {'c', 'C', 'i', 'I', 'e', 'E', 'a', 'A', ';', ':', '-', '_', '`', '~', '.', '>', 'h', 'H', 't', 'T', 's', 'S', 'n', 'N'},
      {'x', 'X', 'y', 'Y', 'o', 'O', 'u', 'U', ',', '<', 'q', 'Q', 'z', 'Z', '\'', '"', 'l', 'L', 'd', 'D', 'w', 'W', 'j', 'J'},
      {'k', 'K', 'v', 'V', 'b', 'B', 'g', 'G', '=', '+', ' ', ' ', '\\', '|', '/', '?', 'r', 'R', 'm', 'M', 'f', 'F', 'p', 'P'},
      {'1', '!', '2', '@', '3', '#', '4', '$', '5', '%', '[', '{', ']', '}', '6', '^', '7', '&', '8', '*', '9', '(', '0', ')'}};
  private final Logger logger = LogManager.getLogger();

  public My1Keyboard() {
    super("MyOne");
    initializeLayout(myLayout);
  }
}

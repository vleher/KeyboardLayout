package com.lostsaloon.keyboard;

import com.lostsaloon.keyboard.key.GenericKey;

public interface Keyboard {
  GenericKey getKey(char k);

  GenericKey getKey(String str, Integer hand);

  String getName();

  @Override
  String toString();
}

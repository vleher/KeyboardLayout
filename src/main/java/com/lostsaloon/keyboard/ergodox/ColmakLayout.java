package com.lostsaloon.keyboard.ergodox;

public class ColmakLayout extends ErgodoxEZ {
  final String row0 = "`~1!2@3#4$5%    6^7&8*9(0)-_";
  final String row1 = "  qQwWfFpPgG[{]}jJlLuUyY;:\\|";
  final String row2 = "=+aArRsStTdD    hHnNeEiIoO'\"";
  final String row3 = "  zZxXcCvVbB    kKmM,<.>/?  ";
  final String row4 = "                            ";

  public ColmakLayout() {
    super("Colm");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}

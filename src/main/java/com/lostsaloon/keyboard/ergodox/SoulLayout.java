package com.lostsaloon.keyboard.ergodox;

public class SoulLayout extends ErgodoxEZ {
  final String row0 = "`~1!2@3#4$5%-_=+6^7&8*9(0)  ";
  final String row1 = "  qQwWlLdDpP[{]}kKmMuUyY;:\\|";
  final String row2 = "  aAsSrRtTgG    fFnNeEiIoO  ";
  final String row3 = "  '\"zZxXcCvV  jJbBhH,<.>/?  ";
  final String row4 = "                            ";

  public SoulLayout() {
    super("Soul");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}

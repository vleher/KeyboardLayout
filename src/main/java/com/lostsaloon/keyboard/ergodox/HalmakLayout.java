package com.lostsaloon.keyboard.ergodox;

public class HalmakLayout extends ErgodoxEZ {
  final String row0 = "`~1!2@3#4$5%-_=+6^7&8*9(0)  ";
  final String row1 = "  wWlLrRbBzZ;:qQuUdDjJ[{]}\\|";
  final String row2 = "  sShHnNtT,<    .>aAeEoOiI'\"";
  final String row3 = "  fFmMvVcC/?g    GpPxXkKyY  ";
  final String row4 = "                            ";

  public HalmakLayout() {
    super("Halm");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}

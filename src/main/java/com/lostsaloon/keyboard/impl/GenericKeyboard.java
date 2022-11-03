package com.lostsaloon.keyboard.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.lostsaloon.keyboard.Keyboard;
import com.lostsaloon.keyboard.key.GenericKey;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class GenericKeyboard implements Keyboard {
	public static final Integer COLUMNS = 12;
	public static final Integer ROWS = 4;
    // (0=left,1=right) (1=top,0=middle,2=bottom)
    // (0=index,1=middle,2=ring,3=pinky,4,5=indexlat)
    protected final GenericKey[][] keys;
    final List<GenericKey> keyList = new ArrayList<>();
    final Map<String, GenericKey> keyMap = new HashMap<>();
    private final Logger logger = LogManager.getLogger();
    private final String name;
	// Row Penalties
	// home row: 0, top row: 1, bottom row: 2
	// row change: ht:1, th:1, hb:1, bh:1, tb:2, bt:2

	// Finger Penalties
	// index: 0, middle: 0, ring:1, pinky:2
	// same finger + row change: 1
	// lateral stretch: 0,1,2

	// Hand Penalties
	// Same hand: 1

	// 1210 => 2210 (left index to right index) : 0 (a +/- 1000 - b)
	// 2220 => 2210 (rmm to rmi) : 2220 - 1000 - 2210 = -990
	// 1340 => 1140 (lbp to ltp) : -800

	public GenericKeyboard(String name) {
		this.name = name;
		keys = new GenericKey[ROWS][COLUMNS];
		for (int i = 0; i < ROWS; i++) {
			for (int j = 0; j < COLUMNS; j++) {
				GenericKey key = new GenericKey(i, j);
				keys[i][j] = key;
				keyList.add(key);
			}
		}
	}

    @Override
    public GenericKey getKey(char k) {
		String str = "" + k;
		return getKey(str, null);
	}

    @Override
    public GenericKey getKey(String str, Integer hand) {
		logger.debug("Getting key for {}", str);

		if (keyMap.get(str) != null) {
			return keyMap.get(str);
		}

		Optional<GenericKey> first = keyList.stream()
				.filter(key -> {
					if (Character.isLetter(str.charAt(0))) {
						return key.getPrimaryKey() == null;
					} else {
						return key.getPrimaryKey() == null || key.getSecondaryKey() == null;
					}
				})
				.filter(key -> {
					if (hand != null) {
						return key.getHand()
								.equals(hand);
					}
					return true;
				})
				.min(Comparator.comparing(GenericKey::getPriority));
		if (first.isPresent()) {
			GenericKey key = first.get();

			if (Character.isLetter(str.charAt(0))) {
				key.setPrimaryKey(str);
				key.setSecondaryKey(str.toUpperCase());
			} else {
				if (key.getPrimaryKey() == null) {
					key.setPrimaryKey(str);
				} else {
					key.setSecondaryKey(str);
				}
			}
			keyMap.put(str, key);
			return key;
		}

		return null;
	}

    @Override
    public String getName() {
		return name;
	}

    protected void initializeLayout(char[][] layout) {
		logger.debug("layout rows:{} cols:{}", layout.length, layout[0].length);
		for (int i = 0; i < ROWS; i++) {
			for (int j = 0; j < COLUMNS; j++) {
				keys[i][j].setPrimaryKey("" + layout[i][j * 2]);
				keys[i][j].setSecondaryKey("" + layout[i][j * 2 + 1]);
				keyMap.put("" + layout[i][j * 2], keys[i][j]);
				keyMap.put("" + layout[i][j * 2 + 1], keys[i][j]);
			}
		}
	}

    @Override
    public String toString() {
		StringBuilder layout = new StringBuilder();

		printRow(layout, 3);
		printRow(layout, 1);
		printRow(layout, 0);
		printRow(layout, 2);

		return "GenericKeyboard:" + getName() + "\n\n" + layout + "\n";
	}

    void printRow(StringBuilder layout, int row) {
		for (int i = 0; i < keys[0].length; i++) {
			layout.append(keys[row][i])
					.append("\t");
		}
		layout.append("\n");
	}
}

package com.lostsaloon.keyboard.ergodox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

import org.apache.commons.configuration2.XMLConfiguration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.lostsaloon.keyboard.key.ErgodoxKey;

public class ErgodoxEZ {
	public static final Integer COLUMNS = 14;
	public static final Integer ROWS = 5;
	private static final String COMMA_DELIMITER = ",";
	protected final ErgodoxKey[][] keyList = new ErgodoxKey[ROWS][COLUMNS];
	final List<Integer> difficultyList = new ArrayList<>();
	private final Logger logger = LogManager.getLogger();
	private final String name;

	public ErgodoxEZ(final String name) {
		this.name = name;

		XMLConfiguration layoutXML = null;
		try {
			layoutXML = new Configurations().xml("ergodox-layout.xml");
		} catch (final ConfigurationException e) {
			logger.error(e);
		}
		final String difficulty = layoutXML.get(String.class, "difficulty");
		try (Scanner scanner = new Scanner(difficulty)) {
			while (scanner.hasNextLine()) {
				difficultyList.addAll(getRecordFromLine(scanner.nextLine()));
			}
		}
		logger.debug("{}", difficultyList);
		for (int i = 0; i < ROWS; i++) {
			for (int j = 0; j < COLUMNS; j++) {
				keyList[i][j] = getKeyWithDefaultValues(i, j);
			}
		}
	}

	private List<Integer> getRecordFromLine(final String line) {
		final List<Integer> values = new ArrayList<>();
		try (Scanner rowScanner = new Scanner(line)) {
			rowScanner.useDelimiter(COMMA_DELIMITER);
			while (rowScanner.hasNext()) {
				values.add(Integer.valueOf(rowScanner.next().trim()));
			}
		}
		return values;
	}

	public ErgodoxKey getKeyWithDefaultValues(final int row, final int column) {
		final ErgodoxKey ergodoxKey = new ErgodoxKey();
		ergodoxKey.setEnabled(true);
		ergodoxKey.setRow(row);
		ergodoxKey.setColumn(column);
		assignHand(ergodoxKey);
		assignFinger(ergodoxKey);
		assignDifficulty(ergodoxKey);
		disableKeys(ergodoxKey);
		return ergodoxKey;
	}

	private void assignHand(final ErgodoxKey ergodoxKey) {
		if (ergodoxKey.getColumn() < 8) {
			ergodoxKey.setHand(1);
		} else {
			ergodoxKey.setHand(0);
		}
	}

	private void assignFinger(final ErgodoxKey ergodoxKey) {
		switch (ergodoxKey.getColumn()) {
			case 0:
			case 1:
			case 12:
			case 13:
				ergodoxKey.setFinger(3);
				break;
			case 2:
			case 11:
				ergodoxKey.setFinger(2);
				break;
			case 3:
			case 10:
				ergodoxKey.setFinger(1);
				break;
			case 4:
			case 5:
			case 6:
			case 7:
			case 8:
			case 9:
				ergodoxKey.setFinger(0);
				break;
		}
	}

	private void assignDifficulty(final ErgodoxKey ergodoxKey) {
		ergodoxKey.setDifficulty(
				difficultyList.get((ergodoxKey.getRow() * 14) + ergodoxKey.getColumn()));
	}

	private void disableKeys(final ErgodoxKey ergodoxKey) {
		if ((ergodoxKey.getRow() == 2)
				&& ((ergodoxKey.getColumn() == 6) || (ergodoxKey.getColumn() == 7))) {
			ergodoxKey.setEnabled(false);
		} else {
			ergodoxKey.setEnabled((ergodoxKey.getRow() != 4) || (ergodoxKey.getColumn() <= 4)
					|| (ergodoxKey.getColumn() >= 9));
		}
	}

	protected void assignKeyValues(final String s) {
		if (s.length() != (ROWS * COLUMNS * 2)) {
			logger.error("{} layout has only {} keys", getName(), s.length());
		}
		final char[] chars = s.toCharArray();

		for (int i = 0; i < ROWS; i++) {
			for (int j = 0; j < COLUMNS; j++) {
				final ErgodoxKey currentKey = keyList[i][j];
				final int kIndex = (i * COLUMNS * 2) + (j * 2);
				currentKey.setPrimaryKey("" + chars[kIndex]);
				currentKey.setSecondaryKey("" + chars[kIndex + 1]);
			}
		}
	}

	public String getName() {
		logger.traceEntry("Entering getName");
		return name;
	}

	public ErgodoxKey getKey(final char k) {
		logger.traceEntry("Entering getKey");
		return getKey("" + k);
	}

	private ErgodoxKey getKey(final String s) {
		final List<ErgodoxKey> result = Arrays.stream(keyList).flatMap(Arrays::stream)
				.filter(ErgodoxKey::getEnabled).parallel().filter(key -> {
					if ((key.getPrimaryKey() != null) && key.getPrimaryKey().equals(s)) {
						return true;
					}
					return (key.getSecondaryKey() != null) && key.getSecondaryKey().equals(s);
				}).collect(Collectors.toList());
		if (result.size() > 1) {
			logger.debug("{} mapped to two different keys in {}", s, getName());
		} else if (result.isEmpty()) {
			logger.debug("{} does not have a key in {}", s, getName());
			return null;
		}
		return result.get(0);
	}

	public ErgodoxKey getNextKeyByDifficulty() {
		final Optional<ErgodoxKey> key =
				Arrays.stream(keyList).flatMap(Arrays::stream).filter(ErgodoxKey::getEnabled)
						.filter(k -> (k.getPrimaryKey() == null) || (k.getSecondaryKey() == null))
						.min((t1, t2) -> {
							if (t1.getDifficulty().equals(t2.getDifficulty())) {
								return t1.getRow().compareTo(t2.getRow());
							}
							return t1.getDifficulty().compareTo(t2.getDifficulty());
						});
		if (key.isEmpty()) {
			logger.info("{} does not have a key to assign : {}", getName(), this);
		}
		return key.orElse(null);
	}

	public ErgodoxKey getNextKeyByDifficulty(final Integer hand) {
		final Optional<ErgodoxKey> key =
				Arrays.stream(keyList).flatMap(Arrays::stream).filter(ErgodoxKey::getEnabled)
						.filter(ergodoxKey -> ergodoxKey.getHand().equals(hand))
						.filter(k -> (k.getPrimaryKey() == null) || (k.getSecondaryKey() == null))
						.min(Comparator.comparing(ErgodoxKey::getDifficulty));
		if (key.isEmpty()) {
			logger.info("{} does not have a key to assign : {}", getName(), this);
		}
		return key.orElse(null);
	}

	@Override
	public String toString() {
		final StringBuilder layout = new StringBuilder();
		for (int i = 0; i < ROWS; i++) {
			for (int j = 0; j < COLUMNS; j++) {
				layout.append("\t").append(keyList[i][j]);
			}

			layout.append("\n");
		}
		return "Keyboard:" + getName() + "\n\n" + layout + "\n";
	}
}

package wow.character.model.stats.impl;

import static wow.commons.model.attribute.AttributeId.*;
import static wow.commons.model.attribute.AttributeTarget.OWNER;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
final class L1Keys {
	static final L1Key ARMOR_L1KEY 		= new L1Key(STAMINA, OWNER);
	
	static final L1Key STAMINA_L1KEY 		= new L1Key(STAMINA, OWNER);
	static final L1Key INTELLECT_L1KEY 	= new L1Key(INTELLECT, OWNER);
	static final L1Key SPIRIT_L1KEY 		= new L1Key(SPIRIT, OWNER);

	static final L1Key POWER_L1KEY 		= new L1Key(POWER, OWNER);
	static final L1Key HIT_PCT_L1KEY 		= new L1Key(HIT_PCT, OWNER);
	static final L1Key HIT_RATING_L1KEY 	= new L1Key(HIT_RATING, OWNER);
	static final L1Key CRIT_PCT_L1KEY 		= new L1Key(CRIT_PCT, OWNER);
	static final L1Key CRIT_RATING_L1KEY 	= new L1Key(CRIT_RATING, OWNER);
	static final L1Key HASTE_PCT_L1KEY 	= new L1Key(HASTE_PCT, OWNER);
	static final L1Key HASTE_RATING_L1KEY 	= new L1Key(HASTE_RATING, OWNER);


	static final L1Key[] ALL_L1KEYS = new L1Key[] {
		ARMOR_L1KEY,

		STAMINA_L1KEY,
		INTELLECT_L1KEY,
		SPIRIT_L1KEY,

		POWER_L1KEY,
		HIT_PCT_L1KEY,
		HIT_RATING_L1KEY,
		CRIT_PCT_L1KEY,
		CRIT_RATING_L1KEY,
		HASTE_PCT_L1KEY,
		HASTE_RATING_L1KEY
	};

	private L1Keys() {}
}

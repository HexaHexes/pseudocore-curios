package org.bitwisemadness.pseudocore.curios.shared;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * The mod identity constants, extracted from the entrypoint into a
 * slot-neutral file so both the neoforge and fabric nodes can reference
 * them without depending on the entrypoint class (which is wrapped per
 * target).
 */
public final class PseudocoreCuriosConstants {

    public static final String MOD_ID = "pseudocore_curios";
    public static final String SLOT_ID = "pseudocore";
    public static final int SLOT_COUNT = 6;
    public static final Logger LOGGER = LogUtils.getLogger();

    private PseudocoreCuriosConstants() {
    }
}

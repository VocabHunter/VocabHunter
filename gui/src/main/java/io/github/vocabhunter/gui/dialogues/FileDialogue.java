/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.dialogues;

import java.util.Optional;

public interface FileDialogue {
    Optional<FileChoice> chooseFile();
}

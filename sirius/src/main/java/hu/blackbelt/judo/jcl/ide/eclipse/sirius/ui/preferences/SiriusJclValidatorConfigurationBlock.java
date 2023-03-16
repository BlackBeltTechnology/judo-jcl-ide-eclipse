package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.preferences;

/*-
 * #%L
 * Judo :: Jcl :: Model :: JCL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.swt.widgets.Composite;

import hu.blackbelt.judo.meta.jcl.validation.JclDslValidatorConfigurationBlock;

public class SiriusJclValidatorConfigurationBlock extends JclDslValidatorConfigurationBlock {

    public static final String[] BOOLEAN_VALUES = new String[] { IPreferenceStore.TRUE, IPreferenceStore.FALSE };
    public static final String SPELL_CHECKING = "spell_checking";

    public SiriusJclValidatorConfigurationBlock() {
    }

    @SuppressWarnings("restriction")
    @Override
    protected void fillSettingsPage(Composite composite, int nColumns, int defaultIndent) {
        Composite misc = createSection("Miscellaneous", composite, nColumns);
        addCheckBox(misc, "Spell checking", SPELL_CHECKING, BOOLEAN_VALUES, defaultIndent);
    }

}

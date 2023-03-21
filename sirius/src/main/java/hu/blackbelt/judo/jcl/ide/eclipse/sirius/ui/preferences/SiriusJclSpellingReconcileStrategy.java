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
import org.eclipse.jface.text.source.ISourceViewer;
import org.eclipse.ui.texteditor.spelling.ISpellingProblemCollector;
import org.eclipse.xtext.ui.editor.model.ITokenTypeToPartitionTypeMapperExtension;
import org.eclipse.xtext.ui.editor.preferences.PreferenceStoreAccessImpl;
import org.eclipse.xtext.ui.editor.reconciler.IReconcileStrategyFactory;
import org.eclipse.xtext.ui.editor.reconciler.XtextSpellingReconcileStrategy;

import com.google.inject.Inject;

public class SiriusJclSpellingReconcileStrategy extends XtextSpellingReconcileStrategy {

    private ISpellingProblemCollector spellingProblemCollector;
    private IPreferenceStore preferenceStore;

    public static class Factory implements IReconcileStrategyFactory {

        // This is by default provided by Xtext for the grammar. This is used to access the Xtext-generated preferences page values.
        @Inject
        private PreferenceStoreAccessImpl preferenceStoreAccess;

        @Inject
        private ITokenTypeToPartitionTypeMapperExtension partitionMapperExtension;

        @Override
        public XtextSpellingReconcileStrategy create(ISourceViewer sourceViewer) {
            SiriusJclSpellingReconcileStrategy result = new SiriusJclSpellingReconcileStrategy(sourceViewer);
            result.setPartitionMapperExtension(partitionMapperExtension);
            result.setPreferenceStore(preferenceStoreAccess.getPreferenceStore());
            return result;
        }
    }

    public SiriusJclSpellingReconcileStrategy(ISourceViewer sourceViewer) {
        super(sourceViewer);
    }

    public void setPreferenceStore(IPreferenceStore preferenceStore) {
        this.preferenceStore = preferenceStore;
    }

    @Override
    protected ISpellingProblemCollector createSpellingProblemCollector() {
        // store our instance, because needed for checking if spelling is enabled, and the supertype's instance is not visible
        spellingProblemCollector = super.createSpellingProblemCollector();
        return spellingProblemCollector;
    }

    @Override
    protected boolean isSpellingEnabled() {
        return spellingProblemCollector != null && preferenceStore.getBoolean(SiriusJclValidatorConfigurationBlock.SPELL_CHECKING);
    }

}

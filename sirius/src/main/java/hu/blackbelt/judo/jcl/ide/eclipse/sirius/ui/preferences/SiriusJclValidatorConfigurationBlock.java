package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.preferences;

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

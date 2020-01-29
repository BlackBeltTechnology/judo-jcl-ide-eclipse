package hu.blackbelt.judo.jcl.ide.eclipse.sirius.internal;

import org.eclipse.eef.EEFControlDescription;
import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManagerProvider;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

public class JclSiriusEefLifecycleManagerProvider implements IEEFLifecycleManagerProvider {

	private static final String OPERATION_WIDGET_SUFFIX = "operationBody";

	@Override
	public boolean canHandle(EEFControlDescription controlDescription) {
		return (controlDescription instanceof EEFCustomWidgetDescription && controlDescription.getIdentifier() != null
				&& controlDescription.getIdentifier().endsWith(OPERATION_WIDGET_SUFFIX));
	}

	@Override
	public IEEFLifecycleManager getLifecycleManager(EEFControlDescription controlDescription,
			IVariableManager variableManager, IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
		EEFCustomWidgetDescription description = (EEFCustomWidgetDescription) controlDescription;
		return new JclSiriusEefLifecycleManager(description, variableManager, interpreter, editingContextAdapter);
	}

}

package hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor;

import java.util.Collection;
import java.util.Map;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.tools.api.ui.IExternalJavaAction;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

import hu.blackbelt.judo.meta.esm.operation.Operation;

public class ScriptEditorAction implements IExternalJavaAction {

	@Override
	public void execute(Collection<? extends EObject> selections, Map<String, Object> parameters) {
		try {
			Operation op = (Operation) selections.iterator().next();
			IEditorInput scriptEditorInput = new ScriptEditorInput(op);
			PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().openEditor(scriptEditorInput, "hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor.ScriptEditorPart");
		} catch (PartInitException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}		
	}

	@Override
	public boolean canExecute(Collection<? extends EObject> selections) {
		return true;
	}

}

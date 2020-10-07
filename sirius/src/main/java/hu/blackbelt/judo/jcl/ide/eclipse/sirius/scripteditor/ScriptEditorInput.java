package hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor;

import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPersistableElement;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.preview.EclipseUtil;

public class ScriptEditorInput implements IEditorInput {

	private final Operation operation;

	public ScriptEditorInput(Operation operation) {
		this.operation = operation;
	}
	
	@Override
	public <T> T getAdapter(Class<T> adapter) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean exists() {
		return operation != null;
	}

	@Override
	public ImageDescriptor getImageDescriptor() {
		return EclipseUtil.createImageDescriptor("icons/action.png", "hu.blackbelt.judo.meta.esm.designer");
	}

	@Override
	public String getName() {
		return operation.getFQName();
	}

	@Override
	public IPersistableElement getPersistable() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getToolTipText() {
		// TODO Auto-generated method stub
		return null;
	}

	public Operation getOperation() {
		return operation;
	}
	
	@Override
	public boolean equals(Object obj) {
		return (obj instanceof ScriptEditorInput) && 
				operation.equals(((ScriptEditorInput)obj).getOperation());
	}

}

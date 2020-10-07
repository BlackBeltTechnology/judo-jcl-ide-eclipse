package hu.blackbelt.judo.jcl.ide.eclipse.sirius.scripteditor;

import java.net.URL;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPersistableElement;
import org.osgi.framework.Bundle;

import hu.blackbelt.judo.meta.esm.operation.Operation;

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
		Bundle bundle = Platform.getBundle("hu.blackbelt.judo.meta.esm.designer");
		URL url = bundle.getEntry("icons/action.png");
		if (url != null) {
			return ImageDescriptor.createFromURL(url);
		} else {
			return ImageDescriptor.getMissingImageDescriptor();
		}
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

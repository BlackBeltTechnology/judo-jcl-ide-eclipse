package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

import org.eclipse.emf.ecore.EObject;

public class JclScriptBuildingValidationError {

	private final String description;
	private final EObject source;

	public JclScriptBuildingValidationError(String description, EObject source) {
		this.description = description;
		this.source = source;
	}
	
	public String getDescription() {
		return description;
	}
	
	public EObject getSource() {
		return source;
	}
	
}

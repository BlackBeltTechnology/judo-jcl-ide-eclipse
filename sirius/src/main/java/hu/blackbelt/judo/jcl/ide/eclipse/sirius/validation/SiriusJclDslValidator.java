package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.JqlExpressionBuildingValidator;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;

public class SiriusJclDslValidator extends JclDslValidator {

	public SiriusJclDslValidator() {
	}

	private JclScriptBuildingValidator jclScriptBuildingValidator = new JclScriptBuildingValidator();

	@Check
	public void collectScriptBuildingErrors(JclAction call) {
		if (call.eContainer() == null) {
			EObject currentOperation = ResourceHelper.getCurrentProperty(call.eResource().getResourceSet());
			List<JclScriptBuildingValidationError> errors = jclScriptBuildingValidator.collectScriptBuildingErrors(call,
					currentOperation, false);
			for (JclScriptBuildingValidationError error : errors) {
				if (error.getSource() != null) {
					error(error.getDescription(), error.getSource(), null);
				} else {
					error(error.getDescription(), null);
				}
			}

		}
	}
	
	public void refreshModel() {
		jclScriptBuildingValidator = new JclScriptBuildingValidator();
	}
}

package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.validation.JclDslValidator;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildException;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildingError;

public class SiriusJclDslValidator extends JclDslValidator {

	private final JclScriptBuildingValidator jclScriptBuildingValidator = new JclScriptBuildingValidator();

	@Check
	public void collectScriptBuildingErrors(JclAction call) {
		if (call.eContainer() == null) {
			EObject currentOperation = ResourceHelper.getCurrentOperation(call);
			List<JclScriptBuildingValidationError> errors = jclScriptBuildingValidator.collectScriptBuildingErrors(call,
					currentOperation);
			for (JclScriptBuildingValidationError error : errors) {
				if (error.getSource() != null) {
					error(error.getDescription(), error.getSource(), null);
				} else {
					error(error.getDescription(), null);
				}
			}

		}
	}
}

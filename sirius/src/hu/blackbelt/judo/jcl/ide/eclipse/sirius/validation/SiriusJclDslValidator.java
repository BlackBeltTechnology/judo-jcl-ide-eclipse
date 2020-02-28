package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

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

	@Check
	public void collectScriptBuildingErrors(JclAction call) {
		if (call.eContainer() == null) {
			EObject currentOperation = ResourceHelper.getCurrentElem(call);			
			ScriptBuilderProvider scriptBuilderProvider = new ScriptBuilderProvider(currentOperation.eContainer());
			try {
				scriptBuilderProvider.getScriptBuilder().createScript(call, scriptBuilderProvider.getTypeName(),
						((Operation) currentOperation).getName());
			} catch (JclScriptBuildException e) {
				if (!e.getErrors().isEmpty()) {
					for (JclScriptBuildingError error : e.getErrors()) {
						error(error.getDescription(), error.getJclObject(), null);
					}
				} else {
					error("" + e.getMessage(), e.getJclObject(), null);
				}
			} catch (Exception e) {
				error("" + e.getMessage(), null);
			}
		}
	}
}

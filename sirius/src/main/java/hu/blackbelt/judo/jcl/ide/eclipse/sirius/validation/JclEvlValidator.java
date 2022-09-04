package hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation;

import java.util.List;
import java.util.stream.Collectors;

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.runtime.JclParseException;
import hu.blackbelt.judo.meta.jcl.runtime.JclParser;

public class JclEvlValidator {

	private JclScriptBuildingValidator jclScriptBuildingValidator = new JclScriptBuildingValidator();

	public JclEvlValidator() {

	}

	public String isOk(Object param) {
		String errors = null;
		if (param instanceof Operation) {
			Operation operation = (Operation) param;
			String body = operation.getBody();
			JclParser jclParser = new JclParser();
			try {
				JclAction call = jclParser.parseString(body);
				List<JclScriptBuildingValidationError> scriptBuildingErrors = jclScriptBuildingValidator
						.collectScriptBuildingErrors(call, operation, true);
				if (!scriptBuildingErrors.isEmpty()) {
					errors = scriptBuildingErrors.stream().map(JclScriptBuildingValidationError::getDescription).collect(Collectors.joining(","));
				}
			} catch (JclParseException e) {
				errors = e.getErrors().stream().map(diagnostic -> String.format("%s at %s:%s", diagnostic.getMessage(),
						diagnostic.getLine(), diagnostic.getColumn())).collect(Collectors.joining(", "));

			} catch (Exception e) {
				e.printStackTrace(System.out);
				errors = e.getMessage();
			}
		}
		return errors;
	}

}

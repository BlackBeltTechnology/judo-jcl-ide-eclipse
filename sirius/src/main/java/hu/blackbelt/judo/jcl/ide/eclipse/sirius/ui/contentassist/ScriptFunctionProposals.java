package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractFunctionProposals;
import hu.blackbelt.judo.meta.expression.ObjectExpression;
import hu.blackbelt.judo.meta.script.ActorReference;
import hu.blackbelt.judo.meta.script.TypeReference;

public class ScriptFunctionProposals extends AbstractFunctionProposals {

	public ScriptFunctionProposals() {
		addProposal("ISASSIGNABLE", "isAssignable(|)", "isAssignable(<i>type</i>)", ObjectExpression.class, "Returns true if the object is assignable to a variable of <type>.",
				"Numeric", exp -> !(exp instanceof TypeReference));
		addProposal("PRINCIPAL", "principal()", "principal()", ActorReference.class, "Returns the current principal of the current actor or undefined if the actor is not the current one.",
				"Numeric");		
		addProposal("ISCURRENTACTOR", "isCurrentActor()", "isCurrentActor()", ActorReference.class, "Returns true if the current actor is the one the function is called for.",
				"Numeric");
	}

}
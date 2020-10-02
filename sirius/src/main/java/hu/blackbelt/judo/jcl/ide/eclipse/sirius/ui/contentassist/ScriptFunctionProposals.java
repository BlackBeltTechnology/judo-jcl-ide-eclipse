package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractFunctionProposals;
import hu.blackbelt.judo.meta.expression.ObjectExpression;

public class ScriptFunctionProposals extends AbstractFunctionProposals {

	public ScriptFunctionProposals() {
		addProposal("ISASSIGNABLE", "isAssignable(|)", "isAssignable(<i>type</i>)", ObjectExpression.class, "Returns true if the object is assignable to a variable of <type>.",
				"Numeric");
		;
	}

}
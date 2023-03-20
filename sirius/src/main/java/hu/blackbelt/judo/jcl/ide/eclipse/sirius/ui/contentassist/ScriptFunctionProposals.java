package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

/*-
 * #%L
 * Judo :: Jcl :: Model :: JCL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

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

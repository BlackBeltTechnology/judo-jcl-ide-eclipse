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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.NamespaceElementProposalCollector;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class ExtendedCallProposalProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {

    public ExtendedCallProposalProvider(EObject model, ScriptProposalProviderContext context) {
        super(model, context);
    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> result = new ArrayList<>();
        result.addAll(new LocalVariablesProposalCollector(1000).getProposals(context,
                context.getContentAssistContext().getPreviousModel() == xtextModel ? null : context.getContentAssistContext().getPreviousModel()));
        result.addAll(new NamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, null));
        return result;
    }

}

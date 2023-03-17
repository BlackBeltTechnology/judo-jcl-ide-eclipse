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

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.NamespaceElementProposalCollector;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.jcl.jcldsl.CreateStatement;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.jcl.jcldsl.DeclarationType;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ScriptQualifiedNameElementCompletionProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {


    private static final List<Class<? extends NamespaceElement>> DEFAULT_NAMESPACE_ELEMENTS = Arrays.asList(Package.class, TransferObjectType.class, ActorType.class, EnumerationType.class, Primitive.class);

    public ScriptQualifiedNameElementCompletionProvider(EObject model, ScriptProposalProviderContext context) {
        super(model, context);
    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> result = new ArrayList<>();
        if (xtextModel instanceof QualifiedName) {
            // we are completing a qualified name segment
            QualifiedName qName = (QualifiedName) xtextModel;
            if (qName.eContainer() instanceof DeclarationType) {
                createDeclarationTypeQNamePartCompletion(result, (DeclarationType) qName.eContainer());
            }
            if (qName.eContainer() instanceof Declaration) {
                createDeclarationQNamePartCompletion(result, (Declaration) qName.eContainer());
            } else {
                result.addAll(new ScriptNamespaceElementProposalCollector(DEFAULT_NAMESPACE_ELEMENTS).getProposals(context, qName));
            }
        } else if (xtextModel instanceof DeclarationType) {
            createDeclarationTypeQNamePartCompletion(result, (DeclarationType) xtextModel);
        } else if (xtextModel instanceof Declaration) {
            Declaration declaration = (Declaration) xtextModel;
            createDeclarationQNamePartCompletion(result, declaration);
        } else if (xtextModel instanceof CreateStatement) {
            CreateStatement createStatement = (CreateStatement) xtextModel;
            result.addAll(new ScriptNamespaceElementProposalCollector(Arrays.asList(Package.class, TransferObjectType.class)).getProposals(context, createStatement.getType()));
        } else {
            // we actually started a qualified name somewhere, where an expression is allowed
            result.addAll(new LocalVariablesProposalCollector(Proposal.MAX_PRIORITY).getProposals(context, xtextModel));
            result.addAll(new ScriptNamespaceElementProposalCollector(DEFAULT_NAMESPACE_ELEMENTS).getProposals(context, null));
        }
        return result;
    }

    private void createDeclarationTypeQNamePartCompletion(List<Proposal> result, DeclarationType declarationType) {
        result.addAll(new ScriptNamespaceElementProposalCollector().getProposals(context, declarationType.getQName()));
    }

    private void createDeclarationQNamePartCompletion(List<Proposal> result, Declaration declaration) {
        // right side
        result.addAll(new LocalVariablesProposalCollector(Proposal.MAX_PRIORITY).getProposals(context, xtextModel));
        NamespaceElementProposalCollector proposalCollector = new ScriptNamespaceElementProposalCollector(DEFAULT_NAMESPACE_ELEMENTS);
        result.addAll(proposalCollector.getProposals(context, null));
    }

}

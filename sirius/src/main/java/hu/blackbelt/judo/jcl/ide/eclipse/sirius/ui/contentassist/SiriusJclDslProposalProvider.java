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

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.swt.graphics.Image;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.IImageHelper;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;
import org.eclipse.xtext.ui.editor.contentassist.RepeatedContentAssistProcessor.ModeAware;

import com.google.inject.Inject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.EnumValueProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.ExpressionProposalProviderContext;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.SiriusJqlDslCompletionProposalFactory;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.jcl.ui.contentassist.AbstractJclDslProposalProvider;

public class SiriusJclDslProposalProvider extends AbstractJclDslProposalProvider
        implements ModeAware, SiriusJqlDslCompletionProposalFactory {

    /*
     * After reset, the RepeatedContentAssistProcessor will trigger a mode switch,
     * so we need to have template mode first.
     */
    private boolean templateMode = true;

    private ScriptProposalProviderContext context;

    @Inject
    IImageHelper imageHelper;

    private ScriptProposalProviderContext getProposalProviderContext(ContentAssistContext contentAssistContext) {
        if (context == null) {
            context = new ScriptProposalProviderContext(contentAssistContext);
        } else {
            context.setContentAssistContext(contentAssistContext);
        }
        return context;
    }

    @Override
    public void complete_QualifiedNameElement(EObject model, RuleCall ruleCall, ContentAssistContext context,
            ICompletionProposalAcceptor acceptor) {
        acceptProposals(new ScriptQualifiedNameElementCompletionProvider(model, getProposalProviderContext(context)), context,
                acceptor);
    }

    @Override
    public void complete_DeclarationType(EObject model, RuleCall ruleCall, ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
        EObject xtextModelForCompletion;
        if (model instanceof Declaration) {
            xtextModelForCompletion = ((Declaration) model).getType();
        } else {
            xtextModelForCompletion = model;
        }
        acceptProposals(new ScriptQualifiedNameElementCompletionProvider(xtextModelForCompletion, getProposalProviderContext(context)), context,
                acceptor);
    }

    @Override
    public void complete_ExtendedCall(EObject model, RuleCall ruleCall, ContentAssistContext context,
            ICompletionProposalAcceptor acceptor) {
        acceptProposals(new ExtendedCallProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
    }

    @Override
    public void complete_FeatureHeadName(EObject model, RuleCall ruleCall, ContentAssistContext context,
            ICompletionProposalAcceptor acceptor) {
        acceptProposals(new FeatureHeadNameProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
    }

    @Override
    public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
            ICompletionProposalAcceptor acceptor) {
        // We don't complete keywords
    }

    @Override
    public void completeFunction_Name(EObject model, Assignment assignment, ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
        acceptProposals(new ScriptFunctionNameProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
    }

    @Override
    public void complete_EnumValue(EObject model, RuleCall ruleCall, ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
        acceptProposals(new EnumValueProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
    }

    private void acceptProposals(AbstractProposalProvider<? extends ExpressionProposalProviderContext> provider,
            ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
        if (!templateMode) {
            AbstractProposalProvider.acceptProposals(this, provider, context, acceptor);
        }
    }

    @Override
    public ConfigurableCompletionProposal createCompletionProposal(String proposal, StyledString displayString, Image image, int priority, String prefix,
            ContentAssistContext context) {
        return (ConfigurableCompletionProposal) super.createCompletionProposal(proposal, displayString, image, priority, prefix, context);
    }

    @Override
    public void reset() {
        templateMode = true;
    }

    @Override
    public void nextMode() {
        templateMode = !templateMode;
    }

    @Override
    public boolean isLastMode() {
        return templateMode;
    }

    @Override
    public String getNextCategory() {
        return templateMode ? "Default proposals" : "Template proposals";
    }

    @Override
    public IImageHelper getImageHelper() {
        return imageHelper;
    }

    /**
     * Must be called when the model changes.
     */
    public void refreshModel() {
        this.context = null;
    }

}

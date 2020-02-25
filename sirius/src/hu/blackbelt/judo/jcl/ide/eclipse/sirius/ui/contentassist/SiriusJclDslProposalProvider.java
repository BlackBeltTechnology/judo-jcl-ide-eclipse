package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;

import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.model.ScriptBuilderProvider;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.jcl.jcldsl.Declaration;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclAction;
import hu.blackbelt.judo.meta.jcl.jcldsl.JclNavigationExpression;
import hu.blackbelt.judo.meta.jcl.ui.contentassist.AbstractJclDslProposalProvider;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;
import hu.blackbelt.judo.meta.script.Script;
import hu.blackbelt.judo.meta.script.builder.jcl.JclScriptBuildException;

public class SiriusJclDslProposalProvider extends AbstractJclDslProposalProvider {

	private ScriptBuilderProvider scriptBuilderProvider;

	private void init(ContentAssistContext context) {
		EObject currentElem = getCurrentElem(context);
		if (scriptBuilderProvider == null) {
			scriptBuilderProvider = new ScriptBuilderProvider(currentElem.eContainer());
		}
	}

	private Stream<DataType> dataTypeStream(ContentAssistContext context) {
		Iterable<EObject> iterable = getCurrentElem(context).eResource()::getAllContents;
		return StreamSupport.stream(iterable.spliterator(), true).filter(e -> e instanceof DataType)
				.map(e -> (DataType) e);
	}

	private Stream<Package> packageStream(ContentAssistContext context) {
		Iterable<EObject> iterable = getCurrentElem(context).eResource()::getAllContents;
		return StreamSupport.stream(iterable.spliterator(), true).filter(e -> e instanceof Package)
				.map(e -> (Package) e);
	}

	@Override
	public void complete_CreateStatement(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		super.complete_CreateStatement(model, ruleCall, context, acceptor);
	}

	@Override
	public void complete_Declaration(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		super.complete_Declaration(model, ruleCall, context, acceptor);
	}

	private String qNameString(QualifiedName qName) {
		StringBuilder sb = new StringBuilder();
		if (!qName.getNamespaceElements().isEmpty()) {
			sb.append(String.join("::", qName.getNamespaceElements()));
			sb.append("::");
		}
		if (qName.getName() != null) {
			sb.append(qName.getName());
		}
		return sb.toString();
	}

	@Override
	public void complete_ID(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		if (model instanceof QualifiedName) {
			QualifiedName qName = (QualifiedName) model;
			String qNameString = qNameString(qName);
			packageStream(context).filter(p -> p.getFQName().contains(qNameString)).forEach(p -> {
				acceptor.accept(createCompletionProposal(p.getName(), context));
			});
		}
	}

	@Override
	public void complete_NavigationExpression(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		// TODO Auto-generated method stub
		super.complete_NavigationExpression(model, ruleCall, context, acceptor);
	}

	@Override
	public void complete_QualifiedName(EObject jclElem, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		init(context);
		JclAction jclRoot = (JclAction) context.getRootModel();
		List<EObject> previousSemanticElements = StreamSupport
				.stream(context.getLastCompleteNode().getAsTreeIterable().reverse().spliterator(), false)
				.map(node -> node.getSemanticElement()).collect(Collectors.toList());
		Script script;
		try {
			script = scriptBuilderProvider.getScriptBuilder().createScript((JclAction) jclRoot, scriptBuilderProvider.getTypeName(), 
					((Operation)ResourceHelper.getCurrentElem(jclRoot)).getName());
		} catch (JclScriptBuildException e) {
			script = e.getPartialScript();
		}
		if (jclElem instanceof Declaration) {
			Declaration declaration = (Declaration) jclElem;
			Stream<String> classNameStream = scriptBuilderProvider.getModelAdapter().getAllClasses().stream().map(c -> c.getFQName());
			Stream.concat(classNameStream, dataTypeStream(context).map(dt -> dt.getFQName())).forEach(fqName -> {
				acceptor.accept(createCompletionProposal(fqName, context));
				if (declaration.getType().getName() != null
						&& fqName.toLowerCase().contains(declaration.getType().getName().toLowerCase())) {
					ConfigurableCompletionProposal configurableCompletionProposal = new ConfigurableCompletionProposal(
							fqName, context.getReplaceRegion().getOffset(), declaration.getType().toString().length(),
							fqName.length());
					configurableCompletionProposal.setPriority(1000);
					acceptor.accept(configurableCompletionProposal);
				}
			});
//			dataTypeStream(context).forEach(e -> {
//				acceptor.accept(createCompletionProposal(((DataType) e).getFQName(), context));
//			});
		} else if (jclElem instanceof JclNavigationExpression) {
			JclNavigationExpression navigation = (JclNavigationExpression) jclElem;
		}
		super.complete_QualifiedName(jclElem, ruleCall, context, acceptor);

	}

	private EObject getCurrentElem(ContentAssistContext context) {
		XtextSourceViewer viewer = (XtextSourceViewer) context.getViewer();
		return (EObject) viewer.getData("self");
	}

}

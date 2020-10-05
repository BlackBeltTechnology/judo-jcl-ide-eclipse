package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.List;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.NamespaceElementProposalCollector;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;

public class ScriptNamespaceElementProposalCollector extends NamespaceElementProposalCollector {

	public ScriptNamespaceElementProposalCollector(List<Class<? extends NamespaceElement>> includeOnly) {
		super(includeOnly);
		addScriptExtensions();
	}

	public ScriptNamespaceElementProposalCollector() {
		super();
		addScriptExtensions();
	}

	private void addScriptExtensions() {
		setPriority(ActorType.class, 8);
		setIcon(e -> e instanceof ActorType, "actor.png");
	}

}

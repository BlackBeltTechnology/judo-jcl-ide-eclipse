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

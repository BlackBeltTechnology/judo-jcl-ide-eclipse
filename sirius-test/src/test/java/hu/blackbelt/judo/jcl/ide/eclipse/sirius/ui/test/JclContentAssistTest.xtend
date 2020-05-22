package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.test

import com.google.inject.Inject
import com.google.inject.Provider
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport.InteractiveDialog
import hu.blackbelt.judo.meta.esm.operation.Operation
import hu.blackbelt.judo.meta.esm.structure.EntityType
import java.io.InputStream
import java.util.List
import java.util.function.BiFunction
import org.eclipse.emf.common.util.URI
import org.eclipse.jface.text.contentassist.ICompletionProposal
import org.eclipse.xtext.resource.IResourceFactory
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.resource.XtextResourceSet
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledIfSystemProperty
import org.junit.jupiter.api.^extension.ExtendWith

/**
 * Eclipse plugin test for completion. 
 */
@ExtendWith(InjectionExtension)
@InjectWith(JclSiriusUiInjectorProvider)
class JclContentAssistTest extends AbstractContentAssistTest {

    val testModel = '''
        {
            "package types" : {
                "type Boolean": { name: "Boolean" },
                "type String": { name: "String" }
                
            },
            "package package1": {
                "package es": {
                    "entity E1": {
                        "member boolean1": { type: "Boolean" },
                        "operation op1": { body: "" }
                    },
                    "entity E2" : {
                        "member boolean2": { type: "Boolean" },
                        "operation opE1": { body: "", type: "E1" }
                    }
                }
            },
            "package package2": {
            }
        }
    '''

    SiriusContentAssistTestSupport helper;

    @BeforeEach
    def void createModel() {
        helper = new SiriusContentAssistTestSupport(testModel)
        var entityType = helper.getModel().getElementByName("demo::package1::es::E1")
        currentElement = (entityType as EntityType).operations.findFirst[it|it.name.equals("op1")]
    }

    @Test def void testStarting() {
        newBuilder.assertProposal("this")
        newBuilder.assertProposal("demo::package1")
        newBuilder.assertProposal("demo::package1::es::E1")
        newBuilder.append("E1").assertText("demo::package1::es::E1")
        newBuilder.append("Boo<|>").assertNoProposalAtCursor("demo::types::Boolean")
    }
    
    @Test def void testDeclarationRight() {
        var left = '''var demo::package1::es::E1[] e1s = <|>'''
        newBuilder.append(left).assertProposalAtCursor("this")
        newBuilder.append(left).assertProposalAtCursor("demo::package1::es::E1")
        newBuilder.append(left).assertNoProposalAtCursor("e1s")
        left = '''var demo::package1::es::E1[] e1s = E1'''
        newBuilder.append(left).assertText("demo::package1::es::E1")
    }
    
    @Test def void testFunctionCall() {
        var text = '''
            var demo::package1::es::E2[] e2s_1 = demo::package1::es::E2!sort()
            var demo::package1::es::E2[] e2s_2 = demo::package1::es::E2!sort(e | e2s_1!any().
        '''
        newBuilder.append(text).assertProposal("boolean2");
        text = '''
            var demo::package1::es::E1[] e1s = demo::package1::es::E2!sort()
            var demo::package1::es::E1 e1 = e1s!any()
            var demo::package1::es::E2[] e2s = e1.
        '''
        newBuilder.append(text).assertProposal("boolean1");
        text = '''
            var demo::package1::es::E1[] e1s = demo::package1::es::E2!sort()
            var demo::package1::es::E1 e1 = e1s!sort(e | e.
        '''
        newBuilder.append(text).assertProposal("op1()");
    }

    /*
     * We need to replace the default resource factory with the one provided by
     * the Sirius specific injector, so we need to inject resourceFactory and resourceSetProvider here.
     * Otherwise the existing implementations would just use the default parser etc. coming from the judo-meta-jcl module.
     * This way we can make it use the judo-jcl-ide-eclipse overrides.
     */
    @Inject
    Provider<XtextResourceSet> resourceSetProvider;

    @Inject
    IResourceFactory resourceFactory;

    @Test
    @EnabledIfSystemProperty(named="interactive", matches="true")
    def void interactive() {
        val dialog = new InteractiveDialog(completionListSupplier)
        dialog.open();
    }

    var completionListSupplier = new BiFunction<String, Integer, List<ICompletionProposal>>() {

        override apply(String text, Integer cursorPosition) {
            return newBuilder.append(text).computeCompletionProposals(cursorPosition)
        }

    }
    
    Operation currentElement

    override getResourceFor(InputStream stream) {
        val set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
        val result = resourceFactory.createResource(URI.createURI("Test.jcl"))
        result.load(stream, null)
        set.resources.add(result)
        var resource = result as XtextResource
        var modelResource = resource.resourceSet.createResource(URI.createURI("model_synthetic"))
        modelResource.contents.add(helper.getModel())
        set.resources.add(modelResource)
        set.resources.add(ResourceHelper.createCurrentElementPathResource(helper.getModel(), currentElement, resourceFactory))
        return resource
    }

}

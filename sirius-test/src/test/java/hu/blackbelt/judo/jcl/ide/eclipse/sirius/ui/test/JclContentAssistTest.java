package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.xtext.resource.IResourceFactory;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.extensions.InjectionExtension;
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist.SiriusJclDslProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport.InteractiveDialog;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.util.builder.ActorTypeBuilder;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilder;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.DataMemberBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.GeneralizationBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.TransferObjectTypeBuilder;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.util.builder.*;

@ExtendWith(InjectionExtension.class)
@InjectWith(JclSiriusUiInjectorProvider.class)
public class JclContentAssistTest extends AbstractContentAssistTest {

    private SiriusContentAssistTestSupport helper;

    @Inject
    Injector injector;

    private Model testModel() {
        BooleanType booleanType = BooleanTypeBuilder.create().withName("Boolean").build();
        StringType stringType = StringTypeBuilder.create().withName("String").build();
        DateType dateType = DateTypeBuilder.create().withName("Date").build();
        EnumerationType countryType = EnumerationTypeBuilder.create()
                .withName("Country")
                .withMembers(EnumerationMemberBuilder.create().withName("HU").withOrdinal(1).build(),
                        EnumerationMemberBuilder.create().withName("RO").withOrdinal(3).build())
                .build();
        Package types = PackageBuilder.create().withName("types")
                .withElements(booleanType, stringType, countryType, dateType).build();
        EntityType e1 = EntityTypeBuilder.create().withName("E1")
            .withAttributes(DataMemberBuilder.create().withName("boolean1").withDataType(booleanType).build())
            .withOperations(OperationBuilder.create().withName("op1").withBody("")).build();
        EntityType e2 = EntityTypeBuilder.create().withName("E2")
                .withAttributes(DataMemberBuilder.create().withName("boolean2").withDataType(booleanType).build(),
                        DataMemberBuilder.create().withName("string2").withDataType(stringType).build()).build();
        TransferObjectType uto1 = TransferObjectTypeBuilder.create()
                .withName("Uto1")
                .withAttributes(
                        DataMemberBuilder.create()
                        .withName("e1b1")
                        .withGetterExpression("demo::package1::es::E1!any().boolean1")
                        .withDataType(booleanType).build()).build();
        ActorType actor = ActorTypeBuilder.create().withName("Actor").withPrincipal(e1).build();
        EntityType e1Child = EntityTypeBuilder.create().withName("Child")
                .withGeneralizations(GeneralizationBuilder.create().withTarget(e1)).build();
        Package package1 = PackageBuilder.create().withName("package1").withElements(
                actor,
                PackageBuilder.create().withName("es").withElements(e1, e2, e1Child, uto1).build()).build();
        Package package2 = PackageBuilder.create().withName("package2").build();
        Model model = ModelBuilder.create().withName("demo").withElements(types, package1, package2).build();
        return model;
    }

    @BeforeEach
    public void createModel() throws IOException, URISyntaxException {
        helper = new SiriusContentAssistTestSupport(testModel());
        NamedElement entityType = helper.getModel().getElementByName("demo::package1::es::E1");
        currentElement = ((EntityType)entityType).getOperations().stream().filter(it -> it.getName().equals("op1")).findFirst().get();
    }

    @Test public void testStarting() throws Exception {
        newBuilder().assertProposal("this");
        newBuilder().assertProposal("demo::package1");
        newBuilder().assertProposal("demo::package1::es::E1");
        newBuilder().append("E1").assertProposal("demo::package1::es::E1");
    }

    @Test public void testDeclarationRight() throws Exception {
        String left = "var demo::package1::es::E1[] e1s = <|>";
        newBuilder().append(left).assertProposalAtCursor("this");
        newBuilder().append(left).assertProposalAtCursor("demo::package1::es::E1");
        newBuilder().append(left).assertNoProposalAtCursor("e1s");
        left = "var demo::package1::es::E1[] e1s = E1";
        newBuilder().append(left).assertProposal("demo::package1::es::E1");
    }

    @Test public void testFunctionCall() throws Exception {
        String text =
            "var demo::package1::es::E2[] e2s_1 = demo::package1::es::E2!sort()\n"+
            "var demo::package1::es::E2[] e2s_2 = demo::package1::es::E2!sort(e | e2s_1!any().";
        newBuilder().append(text).assertProposal("boolean2");
        text =
            "var demo::package1::es::E1[] e1s = demo::package1::es::E2!sort()\n"+
            "var demo::package1::es::E1 e1 = e1s!any()\n"+
            "var demo::package1::es::E2[] e2s = e1.";
        newBuilder().append(text).assertProposal("boolean1");
        text =
            "var demo::package1::es::E1[] e1s = demo::package1::es::E2!sort()\n"+
            "var demo::package1::es::E1 e1 = e1s!sort(e | e.";
        newBuilder().append(text).assertProposal("op1()");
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
    public void interactive() {
        InteractiveDialog dialog = new InteractiveDialog(completionListSupplier);
        dialog.open();
    }

    BiFunction<String, Integer, List<ICompletionProposal>> completionListSupplier = new BiFunction<String, Integer, List<ICompletionProposal>>() {

        @Override public List<ICompletionProposal> apply(String text, Integer cursorPosition) {

            ICompletionProposal[] proposals;
            try {
                proposals = newBuilder().append(text).computeCompletionProposals(cursorPosition);
                return Arrays.asList(proposals);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

    };

    Operation currentElement;


    @Override public XtextResource getResourceFor(InputStream stream) {
        XtextResourceSet set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
        Resource result = resourceFactory.createResource(URI.createURI("Test.jcl"));
        try {
            result.load(stream, null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        set.getResources().add(result);
        XtextResource resource = (XtextResource) result;
        Resource modelResource = resource.getResourceSet().createResource(URI.createURI("model_synthetic"));
        modelResource.getContents().add(helper.getModel());
        set.getResources().add(modelResource);
        set.getResources().add(ResourceHelper.createCurrentElementPathResource(helper.getModel(), currentElement, resourceFactory));
        ((SiriusJclDslProposalProvider)injector.getInstance(IContentProposalProvider.class)).refreshModel();
        return resource;
    }

}

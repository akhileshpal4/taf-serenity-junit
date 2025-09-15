package com.akhilesh.test.extensions;

import com.akhilesh.test.dataobjects.common.BaseTestContext;
import com.akhilesh.test.dataobjects.common.TestTag;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.akhilesh.test.utils.controllers.TagProcessor.assumeTestRunnable;

@Slf4j
public class TagProcessingExtension implements InvocationInterceptor {

    @Override
    public void interceptTestTemplateMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        //InvocationInterceptor.super.interceptTestTemplateMethod(invocation, invocationContext, extensionContext);

        Method testMethod= invocationContext.getExecutable();
        Optional<BaseTestContext> contextArg=resolveContext(invocationContext,BaseTestContext.class);

        if(contextArg.isPresent()){
            BaseTestContext ctx=contextArg.get();
            applyTagsTo(testMethod,collectTags(extensionContext,ctx));
            assumeTestRunnable(ctx.getTag());
        }
        invocation.proceed();
    }

    private static <TContext extends BaseTestContext> Optional<TContext> resolveContext(final ReflectiveInvocationContext<Method> invocationCtx,@SuppressWarnings(
            "SameParameterValue") Class<TContext> ctxType){
        return invocationCtx.getArguments().stream().filter(a->ctxType.isAssignableFrom(a.getClass()))
                .map(ctxType::cast).findFirst();
    }

    private static <TContext extends BaseTestContext> List<String> collectTags(ExtensionContext extensionContext,TContext context){
        Set<String> result=new HashSet<>(extensionContext.getTags());
        if(context!=null){
            result.addAll(TestTag.initFrom(context.getTag()).stream().map(TestTag::getTagName).toList());
        }
        return result.stream().toList();
    }

    private static void applyTagsTo(Method method,List<String> tags){
        log.info("[INTERCEPTED] Execution parameterized test: `{}` with the following tags [{}] ",method.getName(),
                String.join("] ,[",tags));
    }
}

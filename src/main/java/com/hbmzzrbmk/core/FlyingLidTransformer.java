package com.hbmzzrbmk.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Thickens the flying lid plate drawn by the main HBMZZ mod so it matches the
 * full-block static lid.
 *
 * <p>{@code RenderRbmkLid} builds each plate cell as a box of height
 * {@code THICKNESS = 0.25F}. That constant is inlined into the render method and
 * is the only {@code 0.25F} in the class. Replacing it with {@code 1.0F} gives a
 * full-height plate. Matching by constant, not by method name, survives reobf
 * ({@code doRender} becomes an SRG name in production).</p>
 *
 * <p>The main HBMZZ mod is optional to this addon - if its class is never
 * loaded this transformer simply never runs. Nothing else is touched.</p>
 */
public class FlyingLidTransformer implements IClassTransformer {

    private static final String TARGET = "com.hbmzz.client.RenderRbmkLid";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || !TARGET.equals(transformedName)) {
            return basicClass;
        }
        try {
            ClassReader reader = new ClassReader(basicClass);
            ClassWriter writer = new ClassWriter(0);
            final int[] patched = {0};
            reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
                @Override
                public MethodVisitor visitMethod(int access, String methodName, String desc,
                                                 String signature, String[] exceptions) {
                    final MethodVisitor mv = super.visitMethod(access, methodName, desc, signature, exceptions);
                    if (mv == null) {
                        return null;
                    }
                    return new MethodVisitor(Opcodes.ASM5, mv) {
                        @Override
                        public void visitLdcInsn(Object cst) {
                            if (cst instanceof Float && Float.floatToRawIntBits((Float) cst)
                                    == Float.floatToRawIntBits(0.25F)) {
                                super.visitLdcInsn(Float.valueOf(1.0F));
                                patched[0]++;
                            } else {
                                super.visitLdcInsn(cst);
                            }
                        }
                    };
                }
            }, 0);
            if (patched[0] == 1) {
                System.out.println("[HBMZZ-RBMK] flying RBMK lid thickened 0.25 -> 1.0 (1 site)");
            } else if (patched[0] > 1) {
                System.err.println("[HBMZZ-RBMK] flying lid patch skipped: "
                        + patched[0] + " candidate constants (expected 1)");
                return basicClass;
            }
            return writer.toByteArray();
        } catch (Throwable t) {
            System.err.println("[HBMZZ-RBMK] flying lid patch failed: " + t);
            return basicClass;
        }
    }
}

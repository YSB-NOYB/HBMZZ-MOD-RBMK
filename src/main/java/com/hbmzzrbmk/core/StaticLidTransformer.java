package com.hbmzzrbmk.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Turns the lid NTM bakes onto every RBMK column top from a thin 0.25-high plate
 * into a full 1x1x1 block.
 *
 * <p>NTM's {@code AbstractRBMKLiddedBakedModel.addLidBox} calls
 * {@code addTexturedBox(list, 0, baseY, 0, 1, baseY + 0.25F, 1, ...)}. That
 * {@code 0.25F} is the only float constant in the whole class - it is the lid's
 * thickness. Replacing it with {@code 1.0F} makes the box span a full block.
 * Matching the constant rather than the (obfuscatable) method name keeps this
 * working in both dev and reobf environments.</p>
 *
 * <p>Only the target class is touched, and only when the exact constant is
 * present. Anything else returns the original bytes untouched.</p>
 */
public class StaticLidTransformer implements IClassTransformer {

    private static final String TARGET = "com.hbm.render.model.AbstractRBMKLiddedBakedModel";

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
                System.out.println("[HBMZZ-RBMK] static RBMK lid thickened 0.25 -> 1.0 (1 site)");
            } else if (patched[0] > 1) {
                // More than one 0.25F appeared: NTM changed its model. Refuse to
                // guess which one is the lid - keep the original bytes.
                System.err.println("[HBMZZ-RBMK] static lid patch skipped: "
                        + patched[0] + " candidate constants (expected 1)");
                return basicClass;
            }
            return writer.toByteArray();
        } catch (Throwable t) {
            System.err.println("[HBMZZ-RBMK] static lid patch failed: " + t);
            return basicClass;
        }
    }
}

package net.ice.curio.graphics.object.pipeline;

import net.ice.curio.graphics.*;
import net.ice.curio.graphics.object.pipeline.state.BlendingState;
import net.ice.curio.graphics.object.pipeline.state.DepthState;
import net.ice.curio.graphics.object.pipeline.state.RasterizationState;
import net.ice.curio.graphics.pass.RenderPass;

import java.nio.channels.Pipe;
import java.util.ArrayList;
import java.util.List;

public abstract class Pipeline {

    public enum PrimitiveType {
        POINT,
        LINE,
        LINE_LOOP,
        LINE_STRIP,
        TRIANGLE,
        TRIANGLE_STRIP,
        TRIANGLE_FAN,
    }

    protected final GraphicsContext context;

    public abstract void bindPipeline(boolean clear);
    public abstract void updateViewport();
    public abstract void updateScissor();
    public abstract void resize(int width, int height);

    protected final PipelineBuilder pipelineInfo;

    protected Pipeline(GraphicsContext context, PipelineBuilder pipelineInfo) {
        this.context = context;
        this.pipelineInfo = pipelineInfo;
    }

    public int getPrimitiveType() {
        return 0;
    }

    public static class PipelineBuilder {

        protected String programName = "";
        protected RenderPassAttachments attachments = null;
        protected RenderPass<?> drawTo = null;
        protected Pipeline.PrimitiveType primitiveType = PrimitiveType.TRIANGLE;
        protected RasterizationState rasterizationState = RasterizationState.DEFAULT;
        protected DepthState depthState = null;
        protected BlendingState blendingState = BlendingState.DEFAULT;
        protected StorageLayout[] storageLayouts;
        protected List<PushConstant> pushConstants = new ArrayList<>();
        protected RenderPassInput renderPassInput;
        protected boolean reverseZ = true;

        protected final GraphicsContext context;

        public PipelineBuilder(GraphicsContext context) {
            this.context = context;
        }

        public PipelineBuilder programName(String programName) {
            this.programName = programName;
            return this;
        }

        public PipelineBuilder renderPassAttachments(RenderPassAttachments attachments) {
            this.attachments = attachments;
            if(attachments.getDepthAttachment() != null && depthState == null) {
                this.depthState = DepthState.DEFAULT;
            }
            return this;
        }

        public PipelineBuilder drawTo(RenderPass<?> drawTo) {
            this.drawTo = drawTo;
            return this;
        }

        public PipelineBuilder primitiveType(Pipeline.PrimitiveType primitiveType) {
            this.primitiveType = primitiveType;
            return this;
        }

        public PipelineBuilder rasterizationState(RasterizationState rasterizationState) {
            this.rasterizationState = rasterizationState;
            return this;
        }

        public PipelineBuilder depthState(DepthState depthState) {
            this.depthState = depthState;
            return this;
        }

        public PipelineBuilder blendingState(BlendingState blendingState) {
            this.blendingState = blendingState;
            return this;
        }

        public PipelineBuilder storageLayouts(StorageLayout... storageLayouts) {
            this.storageLayouts = storageLayouts;
            return this;
        }

        public PipelineBuilder pushConstant(int stage, int size) {
            this.pushConstants.add(new PushConstant(stage, size));
            return this;
        }

        public PipelineBuilder reverseZ(boolean reverseZ) {
            this.reverseZ = reverseZ;
            return this;
        }

        public PipelineBuilder renderPassInput(RenderPassInput renderPassInput) {
            this.renderPassInput = renderPassInput;
            return this;
        }

        public String programName() {
            return programName;
        }

        public RenderPassAttachments renderPassAttachments() {
            return attachments;
        }

        public RenderPass<?> drawTo() {
            return drawTo;
        }

        public Pipeline.PrimitiveType primitiveType() {
            return primitiveType;
        }

        public RasterizationState rasterizationState() {
            return rasterizationState;
        }

        public DepthState depthState() {
            return depthState;
        }

        public BlendingState blendingState() {
            return blendingState;
        }

        public StorageLayout[] storageLayouts() {
            return storageLayouts;
        }

        public List<PushConstant> pushConstants() {
            return pushConstants;
        }

        public RenderPassInput renderPassInput() {
            return renderPassInput;
        }

        public boolean reverseZ() {
            return reverseZ;
        }
    }

    public long getHandle() {
        return 0;
    }
}



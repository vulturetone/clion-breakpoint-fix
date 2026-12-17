package io.github.vulturetone.breakpointfix;

import com.intellij.openapi.vfs.VirtualFile;
import com.jetbrains.cidr.execution.debugger.breakpoints.CidrLineBreakpointPlacementFilter;
import java.util.Set;

// CidrLineBreakpointType.canPutAt asks the placement filters only after the file-type providers
// said no, so this can only add these files back, never take breakpoints away from another language.
public final class BreakpointPlacementFilter implements CidrLineBreakpointPlacementFilter {
  private static final Set<String> EXTENSIONS = Set.of("odin", "rs", "s", "S", "asm");

  @Override
  public boolean canPutAt(VirtualFile file, int line) {
    String extension = file.getExtension();
    // Set.of rejects contains(null), and files without an extension are common.
    return extension != null && EXTENSIONS.contains(extension);
  }
}

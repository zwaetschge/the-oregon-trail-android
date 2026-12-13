/*
 * modules_lazy.c - Clean-room module layout table for The Oregon Trail Lazy JIT builds.
 * Loads TheOregonTrail_Win64_Shipping.exe and UE4.27 PhysX3 DLLs from the user's PC copy at runtime.
 */
#ifdef W64_LAZY_JIT
#include "w64_gen.h"

static const uint32_t k_zero_disp = 0;

const w64_modspec_t w64_modspecs[] = {
    { "TheOregonTrail_Win64_Shipping", "TheOregonTrail/Binaries/Win64/TheOregonTrail_Win64_Shipping.exe", 0x140000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "PxFoundation_x64",              "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/PxFoundation_x64.dll",   0x180000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "PxPvdSDK_x64",                  "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/PxPvdSDK_x64.dll",       0x181000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "PhysX3Common_x64",              "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/PhysX3Common_x64.dll",   0x182000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "PhysX3_x64",                    "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/PhysX3_x64.dll",         0x183000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "PhysX3Cooking_x64",             "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/PhysX3Cooking_x64.dll",  0x184000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "ApexFramework_x64",             "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/ApexFramework_x64.dll",  0x185000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "APEX_Clothing_x64",             "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/APEX_Clothing_x64.dll",  0x186000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "APEX_Legacy_x64",               "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/APEX_Legacy_x64.dll",    0x187000000ull, NULL, &k_zero_disp, NULL, 0 },
    { "NvCloth_x64",                   "Engine/Binaries/ThirdParty/PhysX3/Win64/VS2015/NvCloth_x64.dll",        0x188000000ull, NULL, &k_zero_disp, NULL, 0 },
};

const int w64_nmodspecs = (int)(sizeof(w64_modspecs) / sizeof(w64_modspecs[0]));
#endif /* W64_LAZY_JIT */
